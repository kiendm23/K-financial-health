import { inject, Injectable } from '@angular/core';
import { AssessmentMonth, AssessmentRepository } from '../domain/assessment';
import { isCalendarDate } from '../domain/financial-entry';
import { moneyMinor } from '../domain/money';
@Injectable()
export class AssessmentUseCases {
  private readonly repository = inject(AssessmentRepository);
  history(page: number, size?: number) { return this.repository.history(page, size); }
  list(page: number, status?: string) { return this.repository.list(page, status); }
  detail(id: string) { return this.repository.detail(id); }
  inputs(id: string) { return this.repository.inputs(id); }
  create(startMonth: string, endMonth: string) {
    if (!/^\d{4}-\d{2}$/.test(startMonth) || !/^\d{4}-\d{2}$/.test(endMonth) || startMonth > endMonth)
      throw Error('Chọn tháng bắt đầu và kết thúc hợp lệ.');
    const [year, month] = endMonth.split('-').map(Number);
    const start = startMonth + '-01';
    const end = endMonth + '-' + new Date(year, month, 0).getDate();
    if (!isCalendarDate(start) || !isCalendarDate(end)) throw Error('Kỳ đánh giá không hợp lệ.');
    return this.repository.create(start, end);
  }
  saveReserve(id: string, amount: string, date: string, start: string, end: string) {
    if (moneyMinor(amount) === null) throw Error('Nhập số dư từ 0, tối đa 17 chữ số và 2 số thập phân.');
    if (!isCalendarDate(date) || date < start || date > end)
      throw Error('Ngày xác định số dư phải thuộc kỳ đánh giá.');
    return this.repository.saveReserve(id, amount, date);
  }
  confirmMonth(id: string, month: AssessmentMonth) { return this.repository.confirmMonth(id, month); }
  capture(id: string, revision: string) { return this.repository.capture(id, revision); }
  score(id: string) { return this.repository.score(id); }
  scoreResult(id: string) { return this.repository.scoreResult(id); }
  getRecommendation(id: string) { return this.repository.getRecommendation(id); }
  generateRecommendation(id: string, regenerate = false) {
    return this.repository.generateRecommendation(id, regenerate);
  }
}
