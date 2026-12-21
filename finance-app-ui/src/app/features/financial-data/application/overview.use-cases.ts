import { AssessmentRepository } from '../domain/assessment';
import { Bill } from '../domain/bill';
import { BillRepository } from '../domain/bill.repository';
import { FinancialTransactionRepository } from '../domain/financial-transaction.repository';
import { moneyMinor } from '../domain/money';
import { OverviewMonth, OverviewScores, overviewAddDays, overviewRecentMonths } from '../domain/overview';

export class OverviewUseCases {
  constructor(private readonly assessments: AssessmentRepository,
    private readonly transactions: FinancialTransactionRepository, private readonly bills: BillRepository) {}

  async scores(current: () => boolean): Promise<OverviewScores | null> {
    const rows = new Map<string, import('../domain/assessment-history').AssessmentHistoryEntry>();
    let pages = 1, total: number | null = null;
    for (let page = 0; page < pages; page++) {
      if (!current()) return null;
      const result = await this.assessments.history(page, 100);
      if (!current()) return null;
      if (result.page !== page || result.size !== 100 || (total !== null && total !== result.totalElements))
        throw Error('Lịch sử đã thay đổi trong lúc tải. Vui lòng làm mới.');
      total = result.totalElements; pages = result.totalPages;
      for (const row of result.content) {
        if (rows.has(row.id)) throw Error('Lịch sử đã thay đổi trong lúc tải. Vui lòng làm mới.');
        rows.set(row.id, row);
      }
    }
    if (rows.size !== total) throw Error('Chưa nhận đủ lịch sử đánh giá. Vui lòng làm mới.');
    const completed = [...rows.values()].filter(row => row.completedAt !== null && row.totalScore !== null)
      .sort((a, b) => b.completedAt!.localeCompare(a.completedAt!) ||
        (BigInt(a.id) < BigInt(b.id) ? 1 : a.id === b.id ? 0 : -1));
    return { current: completed[0] ?? null, previous: completed[1] ?? null };
  }
  async liveMonths(today: string, current: () => boolean, count = 3): Promise<OverviewMonth[] | null> {
    if (![3, 6, 12].includes(count)) throw Error('Khoảng thời gian xem biểu đồ không hợp lệ.');
    const months = overviewRecentMonths(today, count), fromDate = months[0] + '-01';
    const series = new Map(months.map(month => [month, { month, income: 0n, expense: 0n }]));
    const seen = new Set<string>();
    let pages = 1, total: number | null = null;
    for (let page = 0; page < pages; page++) {
      if (!current()) return null;
      const result = await this.transactions.list({ fromDate, toDate: today, page, size: 100 });
      if (!current()) return null;
      if (result.page !== page || result.size !== 100 || (total !== null && total !== result.totalElements))
        throw Error('Giao dịch đã thay đổi trong lúc tải. Vui lòng làm mới.');
      total = result.totalElements; pages = result.totalPages;
      for (const row of result.items) {
        const target = series.get(row.transactionDate.slice(0, 7)), amount = moneyMinor(row.amount);
        if (seen.has(row.id) || !target || row.transactionDate < fromDate || row.transactionDate > today || amount === null)
          throw Error('Dữ liệu thu–chi không khớp khoảng ngày. Vui lòng làm mới.');
        seen.add(row.id);
        if (row.transactionType === 'INCOME') target.income += amount;
        if (row.transactionType === 'EXPENSE') target.expense += amount;
      }
    }
    if (seen.size !== total) throw Error('Chưa nhận đủ giao dịch. Vui lòng làm mới.');
    return [...series.values()];
  }
  async upcoming(today: string, current: () => boolean): Promise<Bill[] | null> {
    const toDate = overviewAddDays(today, 30), rows = new Map<string, Bill>();
    let pages = 1, total: number | null = null;
    for (let page = 0; page < pages; page++) {
      if (!current()) return null;
      const result = await this.bills.list({ fromDate: today, toDate, page, size: 100 });
      if (!current()) return null;
      if (result.page !== page || result.size !== 100 || (total !== null && total !== result.totalElements))
        throw Error('Khoản thanh toán đã thay đổi trong lúc tải. Vui lòng làm mới.');
      total = result.totalElements; pages = result.totalPages;
      for (const row of result.items) {
        if (rows.has(row.id) || row.dueDate < today || row.dueDate > toDate)
          throw Error('Khoản thanh toán không khớp khoảng ngày. Vui lòng làm mới.');
        rows.set(row.id, row);
      }
    }
    if (rows.size !== total) throw Error('Chưa nhận đủ khoản thanh toán. Vui lòng làm mới.');
    return [...rows.values()].filter(row => row.paymentStatus !== 'FULLY_PAID')
      .sort((a, b) => a.dueDate.localeCompare(b.dueDate) || (BigInt(a.id) < BigInt(b.id) ? -1 : a.id === b.id ? 0 : 1))
      .slice(0, 4);
  }
}
