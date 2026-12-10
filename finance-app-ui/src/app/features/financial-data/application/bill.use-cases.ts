import { Bill, BillError, BillInput, BillUpdate } from '../domain/bill';
import { BillRepository } from '../domain/bill.repository';
import { isCalendarDate, PaymentStatus, todayDate } from '../domain/financial-entry';
import { moneyDecimal, moneyMinor } from '../domain/money';

export class BillUseCases {
  constructor(private readonly repository: BillRepository) {}
  private requireId(id: string): void {
    if (!/^[1-9]\d*$/.test(id) || BigInt(id) > 9223372036854775807n)
      throw new BillError('VALIDATION_ERROR', 'ID khoản phải thanh toán không hợp lệ.');
  }
  private normalize(input: BillInput): BillInput {
    const billName = input.billName.trim(),
      amount = moneyMinor(input.amountDue);
    if (
      !billName ||
      Array.from(billName).length > 255 ||
      amount === null ||
      amount <= 0n ||
      !isCalendarDate(input.dueDate) ||
      !['UNKNOWN', 'NOT_FULLY_PAID', 'FULLY_PAID'].includes(input.paymentStatus) ||
      (input.fullyPaidAt !== null &&
        (input.paymentStatus !== 'FULLY_PAID' ||
          !isCalendarDate(input.fullyPaidAt) ||
          input.fullyPaidAt > todayDate()))
    )
      throw new BillError(
        'VALIDATION_ERROR',
        'Kiểm tra tên khoản, số tiền, ngày đến hạn và tình trạng thanh toán.',
      );
    return { ...input, billName, amountDue: moneyDecimal(amount) };
  }
  create(input: BillInput) {
    return this.repository.create(this.normalize(input));
  }
  getById(id: string) {
    this.requireId(id);
    return this.repository.getById(id);
  }
  update(current: Bill, input: BillInput) {
    this.requireId(current.id);
    const next = this.normalize(input);
    const patch: { -readonly [K in keyof BillUpdate]: BillUpdate[K] } = {};
    if (next.billName !== current.billName) patch.billName = next.billName;
    if (moneyMinor(next.amountDue) !== moneyMinor(current.amountDue))
      patch.amountDue = next.amountDue;
    if (next.dueDate !== current.dueDate) patch.dueDate = next.dueDate;
    if (next.paymentStatus !== current.paymentStatus) patch.paymentStatus = next.paymentStatus;
    if (next.fullyPaidAt !== current.fullyPaidAt) patch.fullyPaidAt = next.fullyPaidAt;
    if (!Object.keys(patch).length)
      throw new BillError('NO_CHANGES', 'Bạn chưa thay đổi thông tin khoản phải thanh toán.');
    return this.repository.update(current.id, patch);
  }
  async listMonth(
    month: string,
    status: PaymentStatus | '',
    current: () => boolean,
    progress: (loaded: number, total: number) => void,
  ): Promise<readonly Bill[] | null> {
    const fromDate = month + '-01';
    if (
      !isCalendarDate(fromDate) ||
      (status && !['UNKNOWN', 'NOT_FULLY_PAID', 'FULLY_PAID'].includes(status))
    )
      throw new BillError('VALIDATION_ERROR', 'Bộ lọc khoản phải thanh toán không hợp lệ.');
    const [year, number] = month.split('-').map(Number),
      toDate = month + '-' + new Date(year, number, 0).getDate();
    const rows = new Map<string, Bill>();
    let pages = 1,
      expected: number | null = null;
    for (let page = 0; page < pages; page++) {
      if (!current()) return null;
      const result = await this.repository.list({
        fromDate,
        toDate,
        page,
        size: 100,
        ...(status ? { paymentStatus: status } : {}),
      });
      if (!current()) return null;
      if (
        result.page !== page ||
        result.size !== 100 ||
        result.totalPages !== Math.ceil(result.totalElements / 100)
      )
        throw new BillError('INVALID_RESPONSE', 'Phân trang khoản phải thanh toán không hợp lệ.');
      if (expected !== null && expected !== result.totalElements)
        throw new BillError(
          'LIST_CHANGED',
          'Danh sách đã thay đổi trong lúc tải. Hãy làm mới để nhận đủ dữ liệu.',
        );
      expected = result.totalElements;
      pages = result.totalPages;
      for (const row of result.items) {
        if (
          rows.has(row.id) ||
          row.dueDate < fromDate ||
          row.dueDate > toDate ||
          (status && row.paymentStatus !== status)
        )
          throw new BillError(
            'INVALID_RESPONSE',
            'Dữ liệu khoản phải thanh toán không khớp bộ lọc.',
          );
        rows.set(row.id, row);
      }
      progress(rows.size, result.totalElements);
    }
    if (rows.size !== expected)
      throw new BillError('LIST_CHANGED', 'Chưa nhận đủ khoản phải thanh toán. Vui lòng làm mới.');
    return [...rows.values()];
  }
}
