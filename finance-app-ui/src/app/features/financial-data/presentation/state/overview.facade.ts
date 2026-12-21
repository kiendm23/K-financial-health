import { DestroyRef, inject, Injectable, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { AssessmentUseCases } from '../../application/assessment.use-cases';
import { BillUseCases } from '../../application/bill.use-cases';
import { OverviewUseCases } from '../../application/overview.use-cases';
import { AssessmentInputs } from '../../domain/assessment';
import { Bill } from '../../domain/bill';
import { todayDate } from '../../domain/financial-entry';
import { FinancialTransactionError } from '../../domain/financial-transaction';
import { OverviewMonth, OverviewScores } from '../../domain/overview';
import { assessmentFailure } from '../../infrastructure/http/http-assessment.repository';

@Injectable()
export class OverviewFacade {
  private readonly overview = inject(OverviewUseCases);
  private readonly assessments = inject(AssessmentUseCases);
  private readonly bills = inject(BillUseCases);
  private readonly destroy = inject(DestroyRef);
  private readonly auth = inject(AuthFacade);
  private readonly router = inject(Router);
  private request = 0;
  private billRequest = 0;
  private chartRequest = 0;
  private paymentRequest = 0;
  readonly loading = signal(false);
  readonly scores = signal<OverviewScores>({ current: null, previous: null });
  readonly inputs = signal<AssessmentInputs | null>(null);
  readonly months = signal<OverviewMonth[]>([]);
  readonly upcoming = signal<Bill[]>([]);
  readonly scoreError = signal('');
  readonly inputError = signal('');
  readonly chartError = signal('');
  readonly billError = signal('');
  readonly notice = signal('');
  readonly paidBill = signal<Bill | null>(null);
  readonly paymentBusy = signal(false);
  readonly paymentError = signal('');
  readonly today = signal(todayDate());
  readonly chartWindow = signal(3);
  readonly chartLoading = signal(false);

  private current(request: number) { return !this.destroy.destroyed && request === this.request; }
  private async error(error: unknown): Promise<string> {
    if ((error instanceof HttpErrorResponse && error.status === 401) ||
      (error instanceof FinancialTransactionError && error.code === 'SESSION_EXPIRED')) {
      this.auth.invalidateSession(); await this.router.navigate(['/auth/sign-in']); return '';
    }
    return assessmentFailure(error).message || (error instanceof Error && !(error instanceof HttpErrorResponse)
      ? error.message : 'Không tải được dữ liệu. Vui lòng thử lại.');
  }
  async load() {
    if (this.paymentBusy()) return;
    const request = ++this.request;
    this.loading.set(true); this.notice.set(''); this.today.set(todayDate());
    this.scores.set({ current: null, previous: null }); this.inputs.set(null); this.months.set([]); this.upcoming.set([]);
    this.scoreError.set(''); this.inputError.set(''); this.chartError.set(''); this.billError.set('');
    await Promise.all([this.loadAssessment(request), this.loadBills(request), this.loadChart(request)]);
    if (this.current(request)) this.loading.set(false);
  }
  private async loadAssessment(request: number) {
    const [scores, pending] = await Promise.allSettled([
      this.overview.scores(() => this.current(request)), this.assessments.list(0, 'PENDING'),
    ]);
    if (!this.current(request)) return;
    if (scores.status === 'fulfilled' && scores.value) this.scores.set(scores.value);
    else if (scores.status === 'rejected') this.scoreError.set(await this.error(scores.reason));
    if (!this.current(request)) return;
    if (pending.status === 'rejected') this.inputError.set(await this.error(pending.reason));
    if (!this.current(request)) return;
    const period = pending.status === 'fulfilled' ? pending.value.content[0] ?? this.scores().current : null;
    if (period) {
      try {
        const inputs = await this.assessments.inputs(period.id);
        if (!this.current(request)) return;
        this.inputs.set(inputs);
      } catch (error) { if (this.current(request)) this.inputError.set(await this.error(error)); }
    }
  }
  changeChartWindow(count: number) {
    if (![3, 6, 12].includes(count) || this.chartLoading() || count === this.chartWindow()) return;
    this.chartWindow.set(count);
    void this.loadChart(this.request);
  }
  private async loadChart(request: number) {
    const chartRequest = ++this.chartRequest;
    this.chartLoading.set(true); this.chartError.set(''); this.months.set([]);
    try {
      const months = await this.overview.liveMonths(this.today(),
        () => this.current(request) && chartRequest === this.chartRequest, this.chartWindow());
      if (this.current(request) && chartRequest === this.chartRequest && months) this.months.set(months);
    } catch (error) {
      if (this.current(request) && chartRequest === this.chartRequest) this.chartError.set(await this.error(error));
    } finally {
      if (this.current(request) && chartRequest === this.chartRequest) this.chartLoading.set(false);
    }
  }
  private async loadBills(request: number) {
    const billRequest = ++this.billRequest;
    try {
      const rows = await this.overview.upcoming(this.today(), () => this.current(request) && billRequest === this.billRequest);
      if (this.current(request) && billRequest === this.billRequest && rows) { this.upcoming.set(rows); this.billError.set(''); }
    } catch (error) {
      if (this.current(request) && billRequest === this.billRequest) this.billError.set(await this.error(error));
    }
  }
  async beginPaid(id: string) {
    if (this.paymentBusy()) return;
    const request = ++this.paymentRequest;
    this.paymentBusy.set(true); this.paymentError.set(''); this.notice.set('');
    try {
      const row = await this.bills.getById(id);
      if (this.destroy.destroyed || request !== this.paymentRequest) return;
      if (row.paymentStatus === 'FULLY_PAID') {
        this.notice.set('Khoản thanh toán đã được xác nhận trả đủ.'); await this.loadBills(this.request);
      } else this.paidBill.set(row);
    } catch (error) {
      if (!this.destroy.destroyed && request === this.paymentRequest) this.paymentError.set(await this.error(error));
    } finally { if (!this.destroy.destroyed && request === this.paymentRequest) this.paymentBusy.set(false); }
  }
  cancelPaid() {
    if (!this.paymentBusy()) { ++this.paymentRequest; this.paidBill.set(null); this.paymentError.set(''); }
  }
  async confirmPaid(date: string) {
    const row = this.paidBill();
    if (!row || this.paymentBusy()) return;
    this.paymentBusy.set(true); this.paymentError.set('');
    try {
      await this.bills.update(row, { ...row, paymentStatus: 'FULLY_PAID', fullyPaidAt: date });
      if (this.destroy.destroyed) return;
      this.paidBill.set(null); this.notice.set('Đã xác nhận khoản thanh toán.');
      await this.loadBills(this.request);
    } catch (error) { if (!this.destroy.destroyed) this.paymentError.set(await this.error(error)); }
    finally { if (!this.destroy.destroyed) this.paymentBusy.set(false); }
  }
}
