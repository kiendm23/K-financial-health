import { FinancialDataRepository } from '../domain/financial-data.repository';
import { FinancialEntryInput, isCalendarDate, todayDate } from '../domain/financial-entry';
import { moneyDecimal, moneyMinor } from '../domain/money';

export class FinancialInputError extends Error {
  constructor(
    readonly field: string,
    message: string,
  ) {
    super(message);
  }
}
export class FinancialDataUseCases {
  constructor(private readonly repository: FinancialDataRepository) {}
  list() {
    return this.repository.list();
  }
  save(input: FinancialEntryInput, id?: number) {
    if (!isCalendarDate(input.date))
      throw new FinancialInputError('date', 'Vui lòng nhập ngày hợp lệ.');
    if (input.kind !== 'bills' && input.date > todayDate())
      throw new FinancialInputError('date', 'Ngày ghi nhận không được ở tương lai.');
    const amount = moneyMinor(input.amount);
    if (amount === null || amount < 0n || (input.kind !== 'fund' && amount === 0n))
      throw new FinancialInputError(
        'amount',
        input.kind === 'fund'
          ? 'Nhập số dư từ 0, tối đa 2 chữ số thập phân.'
          : 'Nhập số tiền lớn hơn 0, tối đa 2 chữ số thập phân.',
      );
    const description = input.description.trim();
    const maxLength = input.kind === 'bills' ? 255 : 500;
    if (description.length > maxLength || (input.kind === 'bills' && !description))
      throw new FinancialInputError(
        'description',
        `Nhập ${input.kind === 'bills' ? 'tên khoản thanh toán' : 'mô tả'} tối đa ${maxLength} ký tự.`,
      );
    if (
      input.kind === 'expense' &&
      input.isEssential !== null &&
      typeof input.isEssential !== 'boolean'
    )
      throw new FinancialInputError('category', 'Chọn phân loại khoản chi hợp lệ.');
    if (input.kind === 'bills') {
      if (!['UNKNOWN', 'NOT_FULLY_PAID', 'FULLY_PAID'].includes(input.paymentStatus))
        throw new FinancialInputError('paymentStatus', 'Chọn tình trạng thanh toán.');
      if (
        input.fullyPaidAt &&
        (input.paymentStatus !== 'FULLY_PAID' ||
          !isCalendarDate(input.fullyPaidAt) ||
          input.fullyPaidAt > todayDate())
      )
        throw new FinancialInputError('fullyPaidAt', 'Nhập ngày trả đủ hợp lệ, không ở tương lai.');
    }
    return this.repository.save({ ...input, description, amount: moneyDecimal(amount) }, id);
  }
  remove(id: number) {
    return this.repository.remove(id);
  }
}
