import { DestroyRef, inject, Injectable, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { AssessmentUseCases } from '../../application/assessment.use-cases';
import { Assessment, AssessmentRecommendation, AssessmentScoringResult } from '../../domain/assessment';
import { assessmentFailure } from '../../infrastructure/http/http-assessment.repository';

@Injectable()
export class AssessmentResultsFacade {
  private readonly useCases = inject(AssessmentUseCases);
  private readonly destroy = inject(DestroyRef);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthFacade);
  private resultRequest = 0;
  private listRequest = 0;
  private initialList: Promise<void> | null = null;
  readonly periods = signal<Assessment[]>([]);
  readonly selectedId = signal('');
  readonly assessment = signal<Assessment | null>(null);
  readonly result = signal<AssessmentScoringResult | null>(null);
  readonly recommendation = signal<AssessmentRecommendation | null>(null);
  readonly recommendationLoading = signal(false);
  readonly recommendationGenerating = signal(false);
  readonly recommendationError = signal('');
  readonly loading = signal(false);
  readonly listLoading = signal(false);
  readonly error = signal('');
  readonly listError = signal('');
  readonly noScore = signal(false);
  readonly page = signal(0);
  readonly pages = signal(0);

  private current(request: number) { return !this.destroy.destroyed && request === this.resultRequest; }
  private message(error: unknown): string {
    return assessmentFailure(error).message || (error instanceof Error && !(error instanceof HttpErrorResponse)
      ? error.message : 'Không tải được kết quả. Vui lòng thử lại.');
  }
  private async expired(error: unknown): Promise<boolean> {
    if (!(error instanceof HttpErrorResponse) || error.status !== 401) return false;
    this.auth.invalidateSession();
    await this.router.navigate(['/auth/sign-in']);
    return true;
  }
  async loadPage(page: number): Promise<void> {
    const request = ++this.listRequest;
    this.listLoading.set(true);
    this.listError.set('');
    try {
      const rows = await this.useCases.list(page, 'COMPLETED');
      if (this.destroy.destroyed || request !== this.listRequest) return;
      this.periods.set(rows.content);
      this.page.set(page);
      this.pages.set(Number(rows.totalPages));
    } catch (error) {
      if (!this.destroy.destroyed && request === this.listRequest && !await this.expired(error)) this.listError.set(this.message(error));
    } finally {
      if (!this.destroy.destroyed && request === this.listRequest) this.listLoading.set(false);
    }
  }
  async open(id: string | null, force = false): Promise<string | null> {
    if (!force && id === this.selectedId() && (this.result() || this.noScore())) return id;
    const request = ++this.resultRequest;
    this.loading.set(true);
    this.error.set('');
    this.noScore.set(false);
    this.result.set(null);
    this.assessment.set(null);
    this.recommendation.set(null);
    this.recommendationLoading.set(false);
    this.recommendationGenerating.set(false);
    this.recommendationError.set('');
    try {
      this.initialList ??= this.loadPage(0);
      await this.initialList;
      if (!this.current(request)) return null;
      const target = id ?? this.periods()[0]?.id;
      if (!target) { this.selectedId.set(''); return null; }
      this.selectedId.set(target);
      if (!/^[1-9]\d*$/.test(target) || BigInt(target) > 9223372036854775807n) throw Error('Mã kỳ đánh giá không hợp lệ.');
      const [detail, score] = await Promise.allSettled([this.useCases.detail(target), this.useCases.scoreResult(target)]);
      if (!this.current(request)) return null;
      if (detail.status === 'rejected') throw detail.reason;
      if (detail.value.id !== target) throw Error('Dữ liệu kỳ đánh giá không khớp. Vui lòng tải lại.');
      this.assessment.set(detail.value);
      if (score.status === 'rejected') {
        if (assessmentFailure(score.reason).code === 'ASSESSMENT_SCORE_NOT_FOUND') this.noScore.set(true);
        else throw score.reason;
      } else {
        this.result.set(score.value);
        void this.loadRecommendation(target, request);
      }
      return target;
    } catch (error) {
      if (this.current(request) && !await this.expired(error)) this.error.set(this.message(error));
      return null;
    } finally { if (this.current(request)) this.loading.set(false); }
  }
  private async loadRecommendation(assessmentId: string, request: number) {
    this.recommendationLoading.set(true);
    try {
      const recommendation = await this.useCases.getRecommendation(assessmentId);
      if (this.current(request)) this.recommendation.set(recommendation);
    } catch (error) {
      if (!this.current(request) || assessmentFailure(error).code === 'RECOMMENDATION_NOT_FOUND') return;
      if (!await this.expired(error) && this.current(request)) {
        this.recommendationError.set(assessmentFailure(error).message || 'Không tải được gợi ý cải thiện.');
      }
    } finally {
      if (this.current(request)) this.recommendationLoading.set(false);
    }
  }

  async generateRecommendation() {
    const result = this.result();
    if (!result || this.recommendationLoading() || this.recommendationGenerating()) return;

    const regenerate = this.recommendation() !== null;
    const request = this.resultRequest;
    this.recommendationGenerating.set(true);
    this.recommendationError.set('');
    try {
      const recommendation = await this.useCases.generateRecommendation(result.assessmentId, regenerate);
      if (this.current(request)) this.recommendation.set(recommendation);
    } catch (error) {
      if (this.current(request) && !await this.expired(error) && this.current(request)) {
        this.recommendationError.set(assessmentFailure(error).message || 'Không tạo được gợi ý. Vui lòng thử lại.');
      }
    } finally {
      if (this.current(request)) this.recommendationGenerating.set(false);
    }
  }

  async refresh() {
    await this.loadPage(this.page());
    if (!this.destroy.destroyed) await this.open(this.selectedId() || null, true);
  }
}
