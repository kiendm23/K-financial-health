import { DestroyRef, inject, Injectable, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { AssessmentUseCases } from '../../application/assessment.use-cases';
import { AssessmentScoringResult } from '../../domain/assessment';
import { AssessmentComparison, AssessmentHistoryEntry, compareAssessments } from '../../domain/assessment-history';
import { assessmentFailure } from '../../infrastructure/http/http-assessment.repository';
import { historyOrder } from '../components/assessment-history-format';

@Injectable()
export class AssessmentHistoryFacade {
  private readonly useCases = inject(AssessmentUseCases);
  private readonly destroy = inject(DestroyRef);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthFacade);
  private listRequest = 0;
  private comparisonRequest = 0;
  private readonly cache = new Map<string, AssessmentScoringResult>();
  readonly rows = signal<AssessmentHistoryEntry[]>([]);
  readonly selection = signal<AssessmentHistoryEntry[]>([]);
  readonly comparison = signal<AssessmentComparison | null>(null);
  readonly loading = signal(false);
  readonly comparing = signal(false);
  readonly error = signal('');
  readonly comparisonError = signal('');
  readonly page = signal(0);
  readonly pages = signal(0);
  readonly total = signal(0);

  private message(error: unknown) {
    return assessmentFailure(error).message || (error instanceof Error && !(error instanceof HttpErrorResponse)
      ? error.message : 'Không tải được dữ liệu. Vui lòng thử lại.');
  }
  private async expired(error: unknown) {
    if (!(error instanceof HttpErrorResponse) || error.status !== 401) return false;
    this.auth.invalidateSession(); await this.router.navigate(['/auth/sign-in']); return true;
  }
  async loadPage(page: number) {
    const request = ++this.listRequest;
    this.loading.set(true); this.error.set(''); this.rows.set([]); this.page.set(page);
    try {
      const result = await this.useCases.history(page);
      if (this.destroy.destroyed || request !== this.listRequest) return;
      if (!result.content.length && page > 0 && result.totalPages <= page) {
        await this.loadPage(Math.max(0, result.totalPages - 1)); return;
      }
      this.rows.set(result.content); this.page.set(result.page); this.pages.set(result.totalPages); this.total.set(result.totalElements);
    } catch (error) {
      if (!this.destroy.destroyed && request === this.listRequest && !await this.expired(error)) this.error.set(this.message(error));
    } finally { if (!this.destroy.destroyed && request === this.listRequest) this.loading.set(false); }
  }
  selected(id: string) { return this.selection().some(row => row.id === id); }
  toggle(row: AssessmentHistoryEntry) {
    if (this.selected(row.id)) this.selection.update(rows => rows.filter(item => item.id !== row.id));
    else if (this.selection().length < 2) this.selection.update(rows => [...rows, row]);
    else return;
    void this.loadComparison();
  }
  async loadComparison() {
    const request = ++this.comparisonRequest, pair = [...this.selection()].sort(historyOrder);
    this.comparison.set(null); this.comparisonError.set(''); this.comparing.set(false);
    if (pair.length !== 2) return;
    this.comparing.set(true);
    try {
      const results = await Promise.all(pair.map(async row => {
        const cached = this.cache.get(row.id);
        if (cached) return cached;
        const result = await this.useCases.scoreResult(row.id);
        if (!this.destroy.destroyed) this.cache.set(row.id, result);
        return result;
      }));
      if (this.destroy.destroyed || request !== this.comparisonRequest) return;
      this.comparison.set(compareAssessments(pair[0], results[0], pair[1], results[1]));
    } catch (error) {
      if (!this.destroy.destroyed && request === this.comparisonRequest && !await this.expired(error)) this.comparisonError.set(this.message(error));
    } finally { if (!this.destroy.destroyed && request === this.comparisonRequest) this.comparing.set(false); }
  }
  async refresh() {
    this.cache.clear();
    await Promise.all([this.loadPage(this.page()), this.loadComparison()]);
  }
}
