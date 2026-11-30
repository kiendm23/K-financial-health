import { inject, Injectable, signal } from '@angular/core';
import { ListCriteriaUseCase } from '../../application/use-cases/list-criteria.use-case';
import { ListIndicatorsUseCase } from '../../application/use-cases/list-indicators.use-case';
import { CreateIndicatorUseCase } from '../../application/use-cases/create-indicator.use-case';
import { Criterion } from '../../domain/models/criterion';
import { CreateIndicatorInput, Indicator } from '../../domain/models/indicator';
import { CriteriaError } from '../../domain/errors/criteria-error';
import { IndicatorError } from '../../domain/errors/indicator-error';

@Injectable()
export class IndicatorsFacade {
  private readonly listCriteria = inject(ListCriteriaUseCase);
  private readonly listIndicators = inject(ListIndicatorsUseCase);
  private readonly createIndicator = inject(CreateIndicatorUseCase);
  private readonly criteriaItems = signal<readonly Criterion[]>([]);
  private readonly items = signal<readonly Indicator[]>([]);
  private readonly loadingCriteria = signal(false);
  private readonly loadingItems = signal(false);
  private readonly savingState = signal(false);
  private readonly criteriaFailure = signal<IndicatorError | null>(null);
  private readonly listFailure = signal<IndicatorError | null>(null);
  private readonly saveFailure = signal<IndicatorError | null>(null);
  private criteriaRevision = 0;
  private listRevision = 0;
  private currentCriterionId: number | null = null;

  readonly criteria = this.criteriaItems.asReadonly();
  readonly indicators = this.items.asReadonly();
  readonly criteriaLoading = this.loadingCriteria.asReadonly();
  readonly loading = this.loadingItems.asReadonly();
  readonly saving = this.savingState.asReadonly();
  readonly criteriaError = this.criteriaFailure.asReadonly();
  readonly loadError = this.listFailure.asReadonly();
  readonly createError = this.saveFailure.asReadonly();

  async loadCriteria(): Promise<void> {
    const revision = ++this.criteriaRevision;
    this.loadingCriteria.set(true);
    this.criteriaFailure.set(null);
    this.criteriaItems.set([]);
    this.clearIndicators();
    try {
      const criteria = await this.listCriteria.execute();
      if (revision === this.criteriaRevision) {
        this.criteriaItems.set(
          [...criteria].sort((a, b) => a.code.localeCompare(b.code, 'vi', { numeric: true })),
        );
      }
    } catch (error: unknown) {
      if (revision === this.criteriaRevision) this.criteriaFailure.set(this.failure(error));
    } finally {
      if (revision === this.criteriaRevision) this.loadingCriteria.set(false);
    }
  }

  async load(criterionId: number | null): Promise<void> {
    this.clearIndicators();
    this.currentCriterionId = criterionId;
    if (criterionId === null) return;
    const revision = this.listRevision;
    this.loadingItems.set(true);
    try {
      const items = await this.listIndicators.execute(criterionId);
      // Ignore a previous criterion's late response when the user switches quickly.
      if (revision === this.listRevision) this.items.set(this.sorted(items));
    } catch (error: unknown) {
      if (revision === this.listRevision) this.listFailure.set(this.failure(error));
    } finally {
      if (revision === this.listRevision) this.loadingItems.set(false);
    }
  }

  async create(criterionId: number, input: CreateIndicatorInput): Promise<Indicator> {
    if (this.savingState() || this.loadingItems() || this.loadingCriteria()) {
      throw new IndicatorError('BUSY', 'Vui lòng chờ yêu cầu hiện tại hoàn tất.');
    }
    const revision = this.listRevision;
    this.savingState.set(true);
    this.saveFailure.set(null);
    try {
      const created = await this.createIndicator.execute(criterionId, input);
      if (revision === this.listRevision && criterionId === this.currentCriterionId) {
        this.items.update((items) =>
          this.sorted([...items.filter((item) => item.id !== created.id), created]),
        );
      }
      return created;
    } catch (error: unknown) {
      const failure = this.failure(error);
      if (revision === this.listRevision) this.saveFailure.set(failure);
      throw failure;
    } finally {
      this.savingState.set(false);
    }
  }

  clearCreateError(): void {
    this.saveFailure.set(null);
  }

  reset(): void {
    ++this.criteriaRevision;
    this.criteriaItems.set([]);
    this.loadingCriteria.set(false);
    this.criteriaFailure.set(null);
    this.clearIndicators();
  }

  private clearIndicators(): void {
    ++this.listRevision;
    this.currentCriterionId = null;
    this.items.set([]);
    this.loadingItems.set(false);
    this.listFailure.set(null);
    this.saveFailure.set(null);
  }

  private sorted(items: readonly Indicator[]): readonly Indicator[] {
    return [...items].sort((a, b) => a.code.localeCompare(b.code, 'vi', { numeric: true }));
  }

  private failure(error: unknown): IndicatorError {
    if (error instanceof IndicatorError) return error;
    if (error instanceof CriteriaError) return new IndicatorError(error.code, error.message);
    return new IndicatorError('UNKNOWN_ERROR', 'Đã có lỗi xảy ra. Vui lòng thử lại.');
  }
}
