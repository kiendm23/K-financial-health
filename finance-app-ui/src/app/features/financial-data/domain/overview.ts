import { AssessmentInputs } from './assessment';
import { AssessmentHistoryEntry } from './assessment-history';
import { moneyMinor } from './money';

export interface OverviewMonth { month: string; income: bigint; expense: bigint; }
export interface OverviewScores { current: AssessmentHistoryEntry | null; previous: AssessmentHistoryEntry | null; }
export interface OverviewCheck { label: string; detail: string; ready: boolean; tab: string; }
export function overviewChecks(inputs: AssessmentInputs): OverviewCheck[] {
  const captured = !inputs.inputRevision, months = inputs.monthlyInputs.length;
  const confirmed = inputs.monthlyInputs.filter(row => captured || row.confirmed).length;
  const classified = inputs.monthlyInputs.every(row => row.essentialExpenseAmount !== null);
  const reserve = inputs.reserve.availableReserveAmount !== null && inputs.reserve.balanceAsOfDate !== null;
  const bills = inputs.bills.length > 0 && inputs.bills.every(row => row.paymentStatus !== 'UNKNOWN' &&
    (row.paymentStatus !== 'FULLY_PAID' || row.fullyPaidAt !== null));
  return [
    { label: 'Thu nhập', detail: `${confirmed}/${months} tháng xác nhận`, ready: months > 0 && confirmed === months, tab: 'income' },
    { label: 'Chi tiêu', detail: classified ? `${confirmed}/${months} tháng xác nhận` : 'Cần phân loại thiết yếu', ready: months > 0 && confirmed === months && classified, tab: 'expense' },
    { label: 'Quỹ dự phòng', detail: reserve ? inputs.reserve.balanceAsOfDate! : 'Cần bổ sung số dư', ready: reserve, tab: 'fund' },
    { label: 'Khoản phải thanh toán', detail: `${inputs.bills.length} khoản trong kỳ`, ready: bills, tab: 'bills' },
  ];
}
export function overviewMonths(inputs: AssessmentInputs): OverviewMonth[] {
  return inputs.monthlyInputs.map(row => {
    const income = moneyMinor(row.incomeAmount), expense = moneyMinor(row.expenseAmount);
    if (income === null || expense === null) throw Error('Số liệu thu–chi của kỳ chưa hợp lệ. Vui lòng tải lại.');
    return { month: row.monthStart.slice(0, 7), income, expense };
  }).sort((a, b) => a.month.localeCompare(b.month));
}
export function overviewAddDays(date: string, days: number): string {
  const value = new Date(date + 'T12:00:00Z');
  value.setUTCDate(value.getUTCDate() + days);
  return value.toISOString().slice(0, 10);
}
export function overviewDayDifference(after: string, before: string): number {
  return Math.round((Date.parse(after + 'T12:00:00Z') - Date.parse(before + 'T12:00:00Z')) / 86400000);
}
export function overviewRecentMonths(today: string, count = 3): string[] {
  const [year, month] = today.split('-').map(Number);
  return Array.from({ length: count }, (_, index) => new Date(Date.UTC(year, month - count + index, 1)).toISOString().slice(0, 7));
}
