import { Component, DestroyRef, inject, input, signal, viewChild } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { AssessmentUseCases } from '../../application/assessment.use-cases';
import { Assessment, AssessmentInputs, AssessmentMonth, AssessmentRepository } from '../../domain/assessment';
import { dateLabel, monthLabel } from '../../domain/financial-entry';
import { moneyLabel, moneyMinor } from '../../domain/money';
import { assessmentFailure, HttpAssessmentRepository } from '../../infrastructure/http/http-assessment.repository';
import { FinanceIcon } from './finance-icon';
import { ReserveBalanceDraft, ReserveBalancePanel } from './reserve-balance-panel';
import { FinanceMonthPicker } from './finance-month-picker';

@Component({
  selector: 'app-assessment-input-panel',
  imports: [FormsModule, RouterLink, FinanceIcon, ReserveBalancePanel, DatePipe, FinanceMonthPicker],
  providers: [AssessmentUseCases, { provide: AssessmentRepository, useClass: HttpAssessmentRepository }],
  templateUrl: './assessment-input-panel.html',
  styleUrl: './assessment-input-panel.scss',
})
export class AssessmentInputPanel {
  readonly mode = input<'assessment' | 'reserve'>('assessment');
  private readonly reservePanel = viewChild(ReserveBalancePanel);
  private readonly useCases = inject(AssessmentUseCases);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthFacade);
  private readonly destroy = inject(DestroyRef);
  readonly history = signal<Assessment[]>([]);
  readonly inputs = signal<AssessmentInputs | null>(null);
  readonly busy = signal(false);
  readonly error = signal('');
  readonly notice = signal('');
  readonly selectedId = signal('');
  readonly page = signal(0);
  readonly pages = signal(0);
  readonly date = dateLabel;
  readonly month = monthLabel;
  start = '';
  end = '';
  billsComplete = false;

  ngOnInit() {
    this.selectedId.set(this.route.snapshot.queryParamMap.get('assessmentId') ?? '');
    void this.refresh();
  }
  money(value: string | null): string {
    const minor = value === null ? null : moneyMinor(value);
    return minor === null ? 'Chưa có số dư' : moneyLabel(minor);
  }
  periodMonths(): number {
    if (!/^\d{4}-\d{2}$/.test(this.start) || !/^\d{4}-\d{2}$/.test(this.end)) return 0;
    const [sy, sm] = this.start.split('-').map(Number), [ey, em] = this.end.split('-').map(Number);
    return Math.max(0, (ey - sy) * 12 + em - sm + 1);
  }
  private async run(action: () => Promise<void>) {
    if (this.busy() || this.destroy.destroyed) return;
    this.busy.set(true);
    this.error.set('');
    this.notice.set('');
    try { await action(); }
    catch (error) {
      if (this.destroy.destroyed) return;
      if (error instanceof HttpErrorResponse && error.status === 401) {
        this.auth.invalidateSession();
        await this.router.navigate(['/auth/sign-in']);
        return;
      }
      const failure = assessmentFailure(error);
      this.error.set(failure.errors?.map(e => e.message).join(' · ') || failure.message ||
        (error instanceof Error && !(error instanceof HttpErrorResponse) ? error.message : 'Không tải được dữ liệu. Hãy thử lại.'));
    } finally { if (!this.destroy.destroyed) this.busy.set(false); }
  }
  private async list(page: number) {
    const rows = await this.useCases.list(page);
    if (this.destroy.destroyed) return;
    this.history.set(rows.content);
    this.page.set(page);
    this.pages.set(Number(rows.totalPages));
  }
  refresh() {
    return this.run(async () => {
      await this.list(this.page());
      if (this.destroy.destroyed) return;
      const id = this.selectedId() || this.history()[0]?.id;
      if (id) await this.load(id);
    });
  }
  changePage(page: number) { return this.run(() => this.list(page)); }
  select(id: string) { return this.run(() => this.load(id)); }
  private display(value: AssessmentInputs) {
    if (this.destroy.destroyed) return;
    this.inputs.set(value);
    this.billsComplete = false;
  }
  private async remember(id: string) {
    if (this.destroy.destroyed) return;
    this.selectedId.set(id);
    await this.router.navigate([], { relativeTo: this.route, queryParams: { assessmentId: id }, queryParamsHandling: 'merge', replaceUrl: true });
  }
  private async load(id: string) {
    this.inputs.set(null);
    await this.remember(id);
    if (this.destroy.destroyed) return;
    const row = await this.useCases.inputs(id);
    this.display(row);
  }
  create() {
    return this.run(async () => {
      const row = await this.useCases.create(this.start, this.end);
      await this.remember(row.id);
      // Remember the new ID before follow-up GETs so a read retry does not create another period.
      if (this.destroy.destroyed) return;
      this.inputs.set(null);
      this.notice.set('Đã tạo kỳ đánh giá.');
      await this.load(row.id);
      if (!this.destroy.destroyed) await this.list(0);
    });
  }
  openReserveEditor() { this.reservePanel()?.openEditor(); }
  saveReserve(draft: ReserveBalanceDraft) {
    const row = this.inputs();
    if (!row?.inputRevision) return;
    return this.run(async () => {
      await this.useCases.saveReserve(row.assessment.id, draft.amount, draft.date,
        row.assessment.periodStart, row.assessment.periodEnd);
      if (this.destroy.destroyed) return;
      this.notice.set('Đã lưu số dư quỹ dự phòng.');
      await this.load(row.assessment.id);
    });
  }
  confirm(row: AssessmentInputs, month: AssessmentMonth) {
    return this.run(async () => {
      await this.useCases.confirmMonth(row.assessment.id, month);
      if (!this.destroy.destroyed) await this.load(row.assessment.id);
    });
  }
  capture(row: AssessmentInputs) {
    if (!row.inputRevision || !row.validation?.valid || !this.billsComplete) return;
    return this.run(async () => {
      const value = await this.useCases.capture(row.assessment.id, row.inputRevision!);
      this.display(value);
      if (!this.destroy.destroyed) this.notice.set('Đã chốt dữ liệu đầu vào.');
    });
  }
  startScoring(row: AssessmentInputs) {
    if (row.inputRevision) return;
    return this.run(async () => {
      if (row.assessment.status !== 'COMPLETED') await this.useCases.score(row.assessment.id);
      if (!this.destroy.destroyed)
        await this.router.navigate(['/app/results'], { queryParams: { assessmentId: row.assessment.id } });
    });
  }
  checks(row: AssessmentInputs) {
    const months = row.monthlyInputs.length;
    const confirmed = row.monthlyInputs.filter(m => m.confirmed).length;
    const classified = row.monthlyInputs.every(m => m.essentialExpenseAmount !== null);
    const reserve = row.reserve.availableReserveAmount !== null && row.reserve.balanceAsOfDate !== null;
    const bills = row.bills.length > 0 && row.bills.every(b => b.paymentStatus !== 'UNKNOWN' &&
      (b.paymentStatus !== 'FULLY_PAID' || b.fullyPaidAt !== null));
    return [
      { label: 'Thu nhập', ready: months > 0 && confirmed === months, detail: `Đã xác nhận ${confirmed}/${months} tháng`, tab: 'income' },
      { label: 'Chi tiêu', ready: months > 0 && confirmed === months && classified,
        detail: classified ? `Đã xác nhận ${confirmed}/${months} tháng, đã phân loại thiết yếu` : 'Cần phân loại chi thiết yếu và xác nhận số liệu tháng', tab: 'expense' },
      { label: 'Quỹ dự phòng', ready: reserve, detail: reserve ? this.money(row.reserve.availableReserveAmount) + ' · ' + this.date(row.reserve.balanceAsOfDate) : 'Chưa có số dư trong kỳ đã chọn', tab: 'fund' },
      { label: 'Khoản phải thanh toán', ready: bills,
        detail: row.bills.length ? `${row.bills.length} khoản đến hạn trong kỳ` : 'Chưa có khoản đến hạn trong kỳ', tab: 'bills' },
    ];
  }
  missing(row: AssessmentInputs) { return this.checks(row).filter(check => !check.ready).length; }
  missingTab(row: AssessmentInputs) { return this.checks(row).find(check => !check.ready)?.tab ?? 'income'; }
  selectionOnPage() { return this.history().some(row => row.id === this.selectedId()); }
}
