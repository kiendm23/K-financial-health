import { computed, inject, Injectable, OnDestroy, signal } from '@angular/core';
import { ScoringRuleUseCases } from '../../application/scoring-rule.use-cases';
import { ScoringRuleError } from '../../domain/errors/scoring-rule-error';
import { CreateScoringRuleInput, ScoringRule } from '../../domain/models/scoring-rule';

@Injectable()
export class ScoringRulesFacade implements OnDestroy {
  private readonly useCases = inject(ScoringRuleUseCases);
  private readonly items = signal<readonly ScoringRule[]>([]);
  private readonly selection = signal<ScoringRule | null>(null);
  private readonly listBusy = signal(false);
  private readonly detailBusy = signal(false);
  private readonly saveBusy = signal(false);
  private readonly listFailure = signal<ScoringRuleError | null>(null);
  private readonly detailFailure = signal<ScoringRuleError | null>(null);
  private readonly saveFailure = signal<ScoringRuleError | null>(null);
  private listRevision = 0;
  private detailRevision = 0;
  private destroyed = false;
  private selectedId: number | null = null;
  readonly rules = this.items.asReadonly();
  readonly rule = this.selection.asReadonly();
  readonly loading = this.listBusy.asReadonly();
  readonly detailLoading = this.detailBusy.asReadonly();
  readonly saving = this.saveBusy.asReadonly();
  readonly loadError = this.listFailure.asReadonly();
  readonly detailError = this.detailFailure.asReadonly();
  readonly createError = this.saveFailure.asReadonly();
  readonly forbidden = computed(() =>
    [this.loadError(), this.detailError(), this.createError()].some((e) => e?.code === 'FORBIDDEN'),
  );
  readonly sessionExpired = computed(() =>
    [this.loadError(), this.detailError(), this.createError()].some(
      (e) => e?.code === 'SESSION_EXPIRED',
    ),
  );

  async load(): Promise<void> {
    const revision = ++this.listRevision;
    this.listBusy.set(true);
    this.listFailure.set(null);
    this.items.set([]);
    try {
      const rules = await this.useCases.list();
      if (!this.destroyed && revision === this.listRevision) this.items.set(rules);
    } catch (error: unknown) {
      if (!this.destroyed && revision === this.listRevision)
        this.listFailure.set(this.failure(error));
    } finally {
      if (!this.destroyed && revision === this.listRevision) this.listBusy.set(false);
    }
  }
  async select(id: number): Promise<void> {
    if (this.saving()) return;
    this.clearDetail();
    this.selectedId = id;
    const revision = this.detailRevision;
    this.detailBusy.set(true);
    try {
      const rule = await this.useCases.get(id);
      if (!this.destroyed && revision === this.detailRevision) this.selection.set(rule);
    } catch (error: unknown) {
      if (!this.destroyed && revision === this.detailRevision)
        this.detailFailure.set(this.failure(error));
    } finally {
      if (!this.destroyed && revision === this.detailRevision) this.detailBusy.set(false);
    }
  }
  async retryDetail(): Promise<void> {
    if (this.selectedId !== null && !this.detailLoading()) await this.select(this.selectedId);
  }
  async create(input: CreateScoringRuleInput): Promise<ScoringRule | null> {
    if (this.destroyed || this.saving() || this.forbidden()) return null;
    this.saveBusy.set(true);
    this.saveFailure.set(null);
    try {
      const rule = await this.useCases.create(input);
      if (this.destroyed) return null;
      this.clearDetail();
      this.selectedId = rule.id;
      this.selection.set(rule);
      // Refresh errors belong to the list; a successful POST must never look like a failed save.
      void this.load();
      return rule;
    } catch (error: unknown) {
      if (!this.destroyed) this.saveFailure.set(this.failure(error));
      return null;
    } finally {
      if (!this.destroyed) this.saveBusy.set(false);
    }
  }
  clearCreateError(): void {
    this.saveFailure.set(null);
  }
  clearDetail(): void {
    ++this.detailRevision;
    this.selectedId = null;
    this.selection.set(null);
    this.detailBusy.set(false);
    this.detailFailure.set(null);
  }
  ngOnDestroy(): void {
    this.destroyed = true;
    ++this.listRevision;
    ++this.detailRevision;
  }
  private failure(error: unknown): ScoringRuleError {
    return error instanceof ScoringRuleError
      ? error
      : new ScoringRuleError('UNKNOWN_ERROR', 'Đã có lỗi xảy ra. Vui lòng thử lại.');
  }
}
