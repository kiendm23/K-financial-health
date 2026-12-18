import { computed, inject, Injectable, OnDestroy, signal } from '@angular/core';
import { ListCriteriaUseCase } from '../../../scoring-configuration/application/use-cases/list-criteria.use-case';
import { ListIndicatorsUseCase } from '../../../scoring-configuration/application/use-cases/list-indicators.use-case';
import { ListFormulasUseCase } from '../../../scoring-configuration/application/use-cases/list-formulas.use-case';
import { Criterion } from '../../../scoring-configuration/domain/models/criterion';
import { Formula } from '../../../scoring-configuration/domain/models/formula';
import { Indicator } from '../../../scoring-configuration/domain/models/indicator';
import { ScoringRuleUseCases } from '../../../scoring-rules/application/scoring-rule.use-cases';
import { ScoringRule } from '../../../scoring-rules/domain/models/scoring-rule';
import { isScoringRuleCompatible } from '../../domain/policies/scoring-rule-compatibility';
import { isCriterionRuleCompatible } from '../../domain/policies/criterion-rule-compatibility';
import { ScoringModelUseCases } from '../../application/scoring-model.use-cases';
import { ScoringModelError } from '../../domain/errors/scoring-model-error';
import { ModelValidationReport } from '../../domain/models/model-validation';
import {
  ModelCriterion,
  ModelIndicator,
  ModelIndicatorInput,
  ModelVersion,
  ModelVersionInput,
  ModelVersionStatus,
} from '../../domain/models/scoring-model';

@Injectable()
export class ScoringModelsFacade implements OnDestroy {
  private readonly useCases = inject(ScoringModelUseCases);
  private readonly listCriteria = inject(ListCriteriaUseCase);
  private readonly listIndicators = inject(ListIndicatorsUseCase);
  private readonly listFormulas = inject(ListFormulasUseCase);
  private readonly scoringRules = inject(ScoringRuleUseCases);
  private ruleRevision = 0;
  private validationRevision = 0;
  private readonly validationState = signal<ModelValidationReport | null>(null);
  private readonly validationBusy = signal(false);
  private readonly validationFailure = signal<ScoringModelError | null>(null);
  private listRevision = 0;
  private context = 0;
  private selectionRevision = 0;
  private destroyed = false;
  private readonly versionsState = signal<readonly ModelVersion[]>([]);
  private readonly versionState = signal<ModelVersion | null>(null);
  private readonly criteriaState = signal<readonly ModelCriterion[]>([]);
  private readonly linksState = signal<readonly ModelIndicator[]>([]);
  private readonly criterionCatalogState = signal<readonly Criterion[]>([]);
  private readonly indicatorCatalogState = signal<readonly Indicator[]>([]);
  private readonly formulaCatalogState = signal<readonly Formula[]>([]);
  private readonly ruleCatalogState = signal<readonly ScoringRule[]>([]);
  private readonly ruleCatalogBusy = signal(false);
  private readonly ruleCatalogFailure = signal<ScoringModelError | null>(null);
  private readonly selectedId = signal<number | null>(null);
  private readonly countsState = signal<Readonly<Record<number, number>>>({});
  private readonly listBusy = signal(false);
  private readonly versionBusy = signal(false);
  private readonly selectionBusy = signal(false);
  private readonly catalogBusy = signal(false);
  private readonly savingState = signal(false);
  private readonly listFailure = signal<ScoringModelError | null>(null);
  private readonly versionFailure = signal<ScoringModelError | null>(null);
  private readonly selectionFailure = signal<ScoringModelError | null>(null);
  private readonly catalogFailure = signal<ScoringModelError | null>(null);
  private readonly indicatorCatalogFailure = signal<ScoringModelError | null>(null);
  private readonly saveFailure = signal<ScoringModelError | null>(null);
  private readonly noticeState = signal<string | null>(null);
  private readonly editingBlocked = signal(false);

  readonly versions = this.versionsState.asReadonly();
  readonly version = this.versionState.asReadonly();
  readonly criteria = this.criteriaState.asReadonly();
  readonly indicators = this.linksState.asReadonly();
  readonly criterionCatalog = this.criterionCatalogState.asReadonly();
  readonly indicatorCatalog = this.indicatorCatalogState.asReadonly();
  readonly formulaCatalog = this.formulaCatalogState.asReadonly();
  readonly ruleCatalog = this.ruleCatalogState.asReadonly();
  readonly ruleCatalogLoading = this.ruleCatalogBusy.asReadonly();
  readonly ruleCatalogError = this.ruleCatalogFailure.asReadonly();
  readonly counts = this.countsState.asReadonly();
  readonly listLoading = this.listBusy.asReadonly();
  readonly loading = this.versionBusy.asReadonly();
  readonly selectionLoading = this.selectionBusy.asReadonly();
  readonly catalogLoading = this.catalogBusy.asReadonly();
  readonly saving = this.savingState.asReadonly();
  readonly listError = this.listFailure.asReadonly();
  readonly loadError = this.versionFailure.asReadonly();
  readonly selectionError = this.selectionFailure.asReadonly();
  readonly catalogError = this.catalogFailure.asReadonly();
  readonly indicatorCatalogError = this.indicatorCatalogFailure.asReadonly();
  readonly saveError = this.saveFailure.asReadonly();
  readonly notice = this.noticeState.asReadonly();
  readonly validation = this.validationState.asReadonly();
  readonly validating = this.validationBusy.asReadonly();
  readonly validationError = this.validationFailure.asReadonly();
  readonly selectedCriterion = computed(
    () => this.criteria().find((c) => c.id === this.selectedId()) ?? null,
  );
  readonly editable = computed(() => this.version()?.status === 'DRAFT' && !this.editingBlocked());
  readonly busy = computed(() => this.saving() || this.loading() || this.selectionLoading());
  readonly availableCriteria = computed(() =>
    this.criterionCatalog().filter(
      (c) => c.status === 'ACTIVE' && !this.criteria().some((link) => link.criterionId === c.id),
    ),
  );
  readonly availableIndicators = computed(() =>
    this.indicatorCatalog().filter(
      (i) => !this.indicators().some((link) => link.indicatorId === i.id),
    ),
  );
  readonly sessionExpired = computed(() =>
    this.errors().some((e) => e?.code === 'SESSION_EXPIRED'),
  );
  readonly forbidden = computed(() => this.errors().some((e) => e?.code === 'FORBIDDEN'));

  private errors() {
    return [
      this.listError(),
      this.loadError(),
      this.selectionError(),
      this.catalogError(),
      this.ruleCatalogError(),
      this.indicatorCatalogError(),
      this.saveError(),
      this.validationError(),
    ];
  }
  private failure(error: unknown): ScoringModelError {
    if (error instanceof ScoringModelError) return error;
    // Catalog use cases expose their own domain error types, with the same code/message contract.
    if (error instanceof Error && 'code' in error && typeof error.code === 'string')
      return new ScoringModelError(error.code, error.message);
    return new ScoringModelError('UNKNOWN_ERROR', 'Đã có lỗi xảy ra. Vui lòng thử lại.');
  }
  ngOnDestroy(): void {
    this.destroyed = true;
    ++this.context;
    ++this.listRevision;
    ++this.selectionRevision;
    ++this.ruleRevision;
    ++this.validationRevision;
  }
  clearFeedback(): void {
    this.saveFailure.set(null);
    this.noticeState.set(null);
  }
  async loadVersions(status: ModelVersionStatus | null): Promise<void> {
    const revision = ++this.listRevision;
    this.listBusy.set(true);
    this.listFailure.set(null);
    this.versionsState.set([]);
    try {
      const items = await this.useCases.listVersions(status);
      if (!this.destroyed && revision === this.listRevision) this.versionsState.set(items);
    } catch (error: unknown) {
      if (!this.destroyed && revision === this.listRevision)
        this.listFailure.set(this.failure(error));
    } finally {
      if (!this.destroyed && revision === this.listRevision) this.listBusy.set(false);
    }
  }
  async createVersion(input: ModelVersionInput): Promise<ModelVersion | null> {
    if (this.saving() || this.destroyed || this.forbidden()) return null;
    this.savingState.set(true);
    this.clearFeedback();
    try {
      const item = await this.useCases.createVersion(input);
      return this.destroyed ? null : item;
    } catch (error: unknown) {
      if (!this.destroyed) this.saveFailure.set(this.failure(error));
      return null;
    } finally {
      if (!this.destroyed) this.savingState.set(false);
    }
  }
  async openVersion(id: number): Promise<void> {
    this.invalidateValidation();
    const context = ++this.context;
    ++this.selectionRevision;
    this.versionState.set(null);
    this.criteriaState.set([]);
    this.linksState.set([]);
    this.selectedId.set(null);
    this.countsState.set({});
    this.indicatorCatalogState.set([]);
    this.criterionCatalogState.set([]);
    this.formulaCatalogState.set([]);
    this.ruleCatalogState.set([]);
    this.versionFailure.set(null);
    this.selectionFailure.set(null);
    this.indicatorCatalogFailure.set(null);
    this.editingBlocked.set(false);
    this.selectionBusy.set(false);
    this.savingState.set(false);
    this.clearFeedback();
    this.versionBusy.set(true);
    const core = async () => {
      try {
        const [item, criteria] = await Promise.all([
          this.useCases.getVersion(id),
          this.useCases.listCriteria(id),
        ]);
        if (this.destroyed || context !== this.context) return;
        this.versionState.set(item);
        this.criteriaState.set(criteria);
        this.versionBusy.set(false);
        if (criteria[0]) await this.selectCriterion(criteria[0].id);
      } catch (error: unknown) {
        if (!this.destroyed && context === this.context)
          this.versionFailure.set(this.failure(error));
      } finally {
        if (!this.destroyed && context === this.context) this.versionBusy.set(false);
      }
    };
    await Promise.all([core(), this.loadCatalogs(context), this.loadRuleCatalog(context)]);
  }
  invalidateValidation(): void {
    ++this.validationRevision;
    this.validationState.set(null);
    this.validationFailure.set(null);
    this.validationBusy.set(false);
  }
  async validate(versionId = this.version()?.id): Promise<void> {
    if (
      this.destroyed ||
      versionId === undefined ||
      !Number.isSafeInteger(versionId) ||
      versionId <= 0 ||
      this.busy() ||
      this.validating() ||
      this.forbidden()
    )
      return;
    const context = this.context,
      revision = ++this.validationRevision;
    this.validationBusy.set(true);
    this.validationState.set(null);
    this.validationFailure.set(null);
    try {
      const result = await this.useCases.validateVersion(versionId);
      if (!this.destroyed && context === this.context && revision === this.validationRevision)
        this.validationState.set(result);
    } catch (error: unknown) {
      if (!this.destroyed && context === this.context && revision === this.validationRevision)
        this.validationFailure.set(this.failure(error));
    } finally {
      if (!this.destroyed && context === this.context && revision === this.validationRevision)
        this.validationBusy.set(false);
    }
  }
  private async loadRuleCatalog(context: number): Promise<void> {
    const revision = ++this.ruleRevision;
    this.ruleCatalogBusy.set(true);
    this.ruleCatalogFailure.set(null);
    try {
      const rules = await this.scoringRules.list();
      if (!this.destroyed && context === this.context && revision === this.ruleRevision)
        this.ruleCatalogState.set(rules);
    } catch (error: unknown) {
      if (!this.destroyed && context === this.context && revision === this.ruleRevision)
        this.ruleCatalogFailure.set(this.failure(error));
    } finally {
      if (!this.destroyed && context === this.context && revision === this.ruleRevision)
        this.ruleCatalogBusy.set(false);
    }
  }
  async retryRules(): Promise<void> {
    if (!this.saving() && !this.ruleCatalogLoading()) await this.loadRuleCatalog(this.context);
  }
  ruleById(id: number | null): ScoringRule | null {
    return id === null ? null : (this.ruleCatalog().find((rule) => rule.id === id) ?? null);
  }
  private async loadCatalogs(context: number): Promise<void> {
    this.catalogBusy.set(true);
    this.catalogFailure.set(null);
    try {
      const [criteria, formulas] = await Promise.all([
        this.listCriteria.execute('ACTIVE'),
        this.listFormulas.execute(),
      ]);
      if (this.destroyed || context !== this.context) return;
      this.criterionCatalogState.set(criteria);
      this.formulaCatalogState.set(
        [...formulas].sort(
          (a, b) =>
            a.code.localeCompare(b.code, 'vi', { numeric: true }) ||
            a.version - b.version ||
            a.id - b.id,
        ),
      );
    } catch (error: unknown) {
      if (!this.destroyed && context === this.context) this.catalogFailure.set(this.failure(error));
    } finally {
      if (!this.destroyed && context === this.context) this.catalogBusy.set(false);
    }
  }
  async retryCatalogs(): Promise<void> {
    if (!this.saving()) await this.loadCatalogs(this.context);
  }
  async selectCriterion(id: number): Promise<void> {
    const version = this.version();
    const criterion = this.criteria().find((c) => c.id === id);
    if (!version || !criterion || this.saving()) return;
    const context = this.context,
      revision = ++this.selectionRevision;
    this.selectedId.set(id);
    this.linksState.set([]);
    this.indicatorCatalogState.set([]);
    this.selectionFailure.set(null);
    this.indicatorCatalogFailure.set(null);
    this.selectionBusy.set(true);
    const [links, catalog] = await Promise.allSettled([
      this.useCases.listIndicators(version.id, criterion.id),
      this.listIndicators.execute(criterion.criterionId),
    ]);
    if (this.destroyed || context !== this.context || revision !== this.selectionRevision) return;
    if (links.status === 'fulfilled') {
      this.linksState.set(links.value);
      this.countsState.update((counts) => ({
        ...counts,
        [id]: links.value.length,
      }));
    } else {
      this.selectionFailure.set(this.failure(links.reason));
    }
    if (catalog.status === 'fulfilled') this.indicatorCatalogState.set(catalog.value);
    else this.indicatorCatalogFailure.set(this.failure(catalog.reason));
    this.selectionBusy.set(false);
  }
  async publishVersion(): Promise<boolean> {
    const version = this.version();
    if (!version) return false;
    const published = await this.mutate(() => this.useCases.publishVersion(version.id),
      item => this.versionState.set(item), 'Đã công bố phiên bản để áp dụng cho các kỳ mới.');
    if (published) await this.loadVersions(null);
    return published;
  }
  async saveVersion(input: ModelVersionInput): Promise<boolean> {
    const v = this.version();
    return (
      !!v &&
      this.mutate(
        () => this.useCases.updateVersion(v.id, input),
        (item) => this.versionState.set(item),
        'Đã lưu thông tin phiên bản.',
      )
    );
  }
  async addCriterion(criterionId: number): Promise<boolean> {
    const v = this.version();
    if (
      !v ||
      this.catalogLoading() ||
      this.catalogError() ||
      !this.availableCriteria().some((c) => c.id === criterionId)
    )
      return false;
    let createdId: number | null = null;
    const success = await this.mutate(
      () => this.useCases.addCriterion(v.id, criterionId),
      (item) => {
        this.criteriaState.update((items) => [...items, item]);
        this.countsState.update((counts) => ({ ...counts, [item.id]: 0 }));
        createdId = item.id;
      },
      'Đã thêm tiêu chí vào bản nháp.',
    );
    if (success && createdId !== null) await this.selectCriterion(createdId);
    return success;
  }
  async saveWeight(raw: string): Promise<boolean> {
    const v = this.version(),
      c = this.selectedCriterion();
    return (
      !!v &&
      !!c &&
      this.mutate(
        () => this.useCases.updateWeight(v.id, c.id, raw),
        (item) =>
          this.criteriaState.update((items) => items.map((x) => (x.id === item.id ? item : x))),
        raw.trim() ? 'Đã lưu trọng số tiêu chí.' : 'Đã bỏ trọng số tiêu chí.',
      )
    );
  }
  async removeCriterion(): Promise<boolean> {
    const v = this.version(),
      c = this.selectedCriterion();
    if (!v || !c || this.selectionLoading() || this.selectionError()) return false;
    const success = await this.mutate(
      () => {
        if (this.indicators().length)
          throw new ScoringModelError(
            'MODEL_CRITERION_HAS_INDICATORS',
            'Hãy gỡ các cấu hình đặc trưng trước khi gỡ tiêu chí khỏi phiên bản.',
          );
        return this.useCases.removeCriterion(v.id, c.id);
      },
      () => {
        this.criteriaState.update((items) => items.filter((x) => x.id !== c.id));
        this.selectedId.set(null);
        this.linksState.set([]);
        this.indicatorCatalogState.set([]);
      },
      'Đã gỡ tiêu chí khỏi bản nháp.',
    );
    const first = this.criteria()[0];
    if (success && first) await this.selectCriterion(first.id);
    return success;
  }
  async saveCriterionRule(scoringRuleId: number | null): Promise<boolean> {
    const v = this.version(),
      criterion = this.selectedCriterion();
    if (!v || !criterion || scoringRuleId === criterion.scoringRuleId) return false;
    return this.mutate(
      () => {
        if (scoringRuleId !== null) {
          const rule = this.ruleById(scoringRuleId);
          if (
            this.ruleCatalogLoading() ||
            this.ruleCatalogError() ||
            !rule ||
            !isCriterionRuleCompatible(criterion.criterionCode, rule)
          )
            throw new ScoringModelError(
              'VALIDATION_ERROR',
              'Hãy chọn quy tắc đúng hợp đồng tạo điểm của tiêu chí.',
            );
        }
        return this.useCases.updateCriterionRule(v.id, criterion.id, scoringRuleId);
      },
      (item) =>
        this.criteriaState.update((items) =>
          items.map((current) => (current.id === item.id ? item : current)),
        ),
      scoringRuleId === null
        ? 'Đã gỡ quy tắc tạo điểm tiêu chí.'
        : 'Đã lưu quy tắc tạo điểm tiêu chí.',
    );
  }
  async saveIndicator(
    input: ModelIndicatorInput,
    existing: ModelIndicator | null,
  ): Promise<boolean> {
    const v = this.version(),
      c = this.selectedCriterion();
    if (!v || !c || this.selectionError() || this.catalogError() || this.catalogLoading())
      return false;
    if (!existing && (c.criterionStatus !== 'ACTIVE' || this.indicatorCatalogError())) return false;
    return this.mutate(
      () => {
        // An unchanged association may be preserved even when the catalog cannot be fetched.
        if (input.scoringRuleId !== null && input.scoringRuleId !== existing?.scoringRuleId) {
          const rule = this.ruleById(input.scoringRuleId);
          const indicator =
            existing ?? this.indicatorCatalog().find((i) => i.id === input.indicatorId);
          if (
            this.ruleCatalogLoading() ||
            this.ruleCatalogError() ||
            !rule ||
            !indicator ||
            !isScoringRuleCompatible(indicator, rule)
          )
            throw new ScoringModelError(
              'VALIDATION_ERROR',
              'Hãy chọn một phiên bản quy tắc phù hợp từ danh sách đã tải.',
            );
        }
        return existing
          ? this.useCases.updateIndicator(v.id, c.id, existing, input)
          : this.useCases.addIndicator(v.id, c.id, input);
      },
      (item) => {
        this.linksState.update((items) =>
          existing ? items.map((x) => (x.id === item.id ? item : x)) : [...items, item],
        );
        this.countsState.update((counts) => ({
          ...counts,
          [c.id]: this.indicators().length,
        }));
      },
      existing
        ? 'Đã lưu công thức và quy tắc chấm điểm của đặc trưng.'
        : 'Đã thêm cấu hình đặc trưng.',
    );
  }
  async removeIndicator(item: ModelIndicator): Promise<boolean> {
    const v = this.version(),
      c = this.selectedCriterion();
    return (
      !!v &&
      !!c &&
      this.mutate(
        () => this.useCases.removeIndicator(v.id, c.id, item.id),
        () => {
          this.linksState.update((items) => items.filter((x) => x.id !== item.id));
          this.countsState.update((counts) => ({
            ...counts,
            [c.id]: this.indicators().length,
          }));
        },
        'Đã gỡ cấu hình đặc trưng khỏi tiêu chí.',
      )
    );
  }
  private async mutate<T>(
    operation: () => Promise<T>,
    apply: (item: T) => void,
    message: string,
  ): Promise<boolean> {
    if (this.destroyed || !this.editable() || this.busy() || this.forbidden()) return false;
    const context = this.context;
    this.savingState.set(true);
    this.invalidateValidation();
    this.clearFeedback();
    try {
      const result = await operation();
      if (this.destroyed || context !== this.context) return false;
      apply(result);
      this.noticeState.set(message);
      return true;
    } catch (error: unknown) {
      if (!this.destroyed && context === this.context) {
        const failure = this.failure(error);
        this.saveFailure.set(failure);
        if (failure.code === 'SCORING_MODEL_VERSION_NOT_EDITABLE') this.editingBlocked.set(true);
      }
      return false;
    } finally {
      if (!this.destroyed && context === this.context) this.savingState.set(false);
    }
  }
}
