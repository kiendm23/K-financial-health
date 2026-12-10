import { isCalendarDate } from '../domain/financial-entry';
import { FinancialTransactionRepository } from '../domain/financial-transaction.repository';
import {
  FinancialTransaction,
  FinancialTransactionError,
  TransactionInput,
  TransactionUpdate,
} from '../domain/financial-transaction';
import { moneyDecimal, moneyMinor } from '../domain/money';

export class FinancialTransactionUseCases {
  constructor(private readonly repository: FinancialTransactionRepository) {}
  create(input: TransactionInput) {
    return this.repository.create(this.normalize(input));
  }
  update(current: FinancialTransaction, input: TransactionInput) {
    this.requireId(current.id);
    const next = this.normalize(input);
    const patch: { -readonly [K in keyof TransactionUpdate]: TransactionUpdate[K] } = {};
    if (next.transactionDate !== current.transactionDate)
      patch.transactionDate = next.transactionDate;
    if (next.transactionType !== current.transactionType)
      patch.transactionType = next.transactionType;
    if (moneyMinor(next.amount) !== moneyMinor(current.amount)) patch.amount = next.amount;
    if (next.isEssential !== current.isEssential) patch.isEssential = next.isEssential;
    if ((next.description ?? '') !== (current.description ?? ''))
      patch.description = next.description;
    if (Object.keys(patch).length === 0)
      throw new FinancialTransactionError('NO_CHANGES', 'Bạn chưa thay đổi thông tin giao dịch.');
    return this.repository.update(current.id, patch);
  }
  remove(id: string) {
    this.requireId(id);
    return this.repository.remove(id);
  }
  private normalize(input: TransactionInput): TransactionInput {
    const amount = moneyMinor(input.amount);
    if (
      !isCalendarDate(input.transactionDate) ||
      amount === null ||
      amount <= 0n ||
      !['INCOME', 'EXPENSE', 'INTERNAL_TRANSFER'].includes(input.transactionType) ||
      (input.transactionType !== 'EXPENSE' && input.isEssential !== null) ||
      (input.isEssential !== null && typeof input.isEssential !== 'boolean') ||
      (input.description !== null && Array.from(input.description).length > 500)
    )
      throw new FinancialTransactionError(
        'VALIDATION_ERROR',
        'Kiểm tra ngày, số tiền, mô tả và phân loại giao dịch.',
      );
    return { ...input, amount: moneyDecimal(amount) };
  }
  private requireId(id: string): void {
    if (!/^[1-9]\d*$/.test(id) || BigInt(id) > 9223372036854775807n)
      throw new FinancialTransactionError('VALIDATION_ERROR', 'ID giao dịch không hợp lệ.');
  }
  getById(id: string) {
    this.requireId(id);
    return this.repository.getById(id);
  }
  async listMonth(
    month: string,
    current: () => boolean,
    progress: (loaded: number, total: number) => void,
  ): Promise<readonly FinancialTransaction[] | null> {
    const fromDate = month + '-01';
    if (!isCalendarDate(fromDate))
      throw new FinancialTransactionError('VALIDATION_ERROR', 'Tháng dữ liệu không hợp lệ.');
    const [year, number] = month.split('-').map(Number);
    const toDate = `${month}-${new Date(year, number, 0).getDate()}`;
    const rows = new Map<string, FinancialTransaction>();
    let expectedTotal: number | null = null;
    let pages = 1;
    for (let page = 0; page < pages; page++) {
      if (!current()) return null;
      const result = await this.repository.list({ fromDate, toDate, page, size: 100 });
      if (!current()) return null;
      if (
        result.page !== page ||
        result.size !== 100 ||
        result.totalPages !== Math.ceil(result.totalElements / 100)
      )
        throw new FinancialTransactionError(
          'INVALID_RESPONSE',
          'Phân trang từ máy chủ không hợp lệ.',
        );
      if (expectedTotal !== null && expectedTotal !== result.totalElements)
        throw new FinancialTransactionError(
          'LIST_CHANGED',
          'Danh sách đã thay đổi trong lúc tải. Hãy làm mới để lấy đủ dữ liệu tháng.',
        );
      expectedTotal = result.totalElements;
      pages = result.totalPages;
      for (const row of result.items) {
        if (rows.has(row.id) || row.transactionDate < fromDate || row.transactionDate > toDate)
          throw new FinancialTransactionError(
            'INVALID_RESPONSE',
            'Danh sách giao dịch không khớp bộ lọc tháng. Hãy làm mới.',
          );
        rows.set(row.id, row);
      }
      progress(rows.size, result.totalElements);
    }
    if (rows.size !== expectedTotal)
      throw new FinancialTransactionError(
        'LIST_CHANGED',
        'Chưa nhận đủ giao dịch trong tháng. Vui lòng thử lại.',
      );
    return [...rows.values()];
  }
}
