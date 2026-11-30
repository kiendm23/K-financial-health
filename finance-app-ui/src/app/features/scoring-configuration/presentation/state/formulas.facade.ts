import { inject, Injectable, signal } from '@angular/core';
import { CreateFormulaUseCase } from '../../application/use-cases/create-formula.use-case';
import { GetFormulaUseCase } from '../../application/use-cases/get-formula.use-case';
import { ListFormulasUseCase } from '../../application/use-cases/list-formulas.use-case';
import { FormulaError } from '../../domain/errors/formula-error';
import { CreateFormulaInput, Formula } from '../../domain/models/formula';

@Injectable()
export class FormulasFacade {
  private readonly listUseCase = inject(ListFormulasUseCase);
  private readonly detailUseCase = inject(GetFormulaUseCase);
  private readonly createUseCase = inject(CreateFormulaUseCase);
  private readonly items = signal<readonly Formula[]>([]);
  private readonly selected = signal<Formula | null>(null);
  private readonly listBusy = signal(false);
  private readonly detailBusy = signal(false);
  private readonly savingState = signal(false);
  private readonly listFailure = signal<FormulaError | null>(null);
  private readonly detailFailure = signal<FormulaError | null>(null);
  private readonly saveFailure = signal<FormulaError | null>(null);
  private listRevision = 0;
  private detailRevision = 0;
  private contextVersion = 0;
  private code: string | null = null;
  private listEnabled = false;
  private detailId: number | null = null;

  readonly formulas = this.items.asReadonly();
  readonly formula = this.selected.asReadonly();
  readonly loading = this.listBusy.asReadonly();
  readonly detailLoading = this.detailBusy.asReadonly();
  readonly saving = this.savingState.asReadonly();
  readonly loadError = this.listFailure.asReadonly();
  readonly detailError = this.detailFailure.asReadonly();
  readonly createError = this.saveFailure.asReadonly();

  async load(code: string | null = null): Promise<void> {
    const revision = ++this.listRevision;
    this.code = code;
    this.listEnabled = true;
    this.listBusy.set(true);
    this.listFailure.set(null);
    this.items.set([]);
    try {
      const items = await this.listUseCase.execute(code);
      if (revision === this.listRevision)
        this.items.set(
          [...items].sort(
            (a, b) =>
              a.code.localeCompare(b.code, 'vi', { numeric: true }) ||
              a.version - b.version ||
              a.id - b.id,
          ),
        );
    } catch (error: unknown) {
      if (revision === this.listRevision) this.listFailure.set(this.failure(error));
    } finally {
      if (revision === this.listRevision) this.listBusy.set(false);
    }
  }

  async select(id: number): Promise<void> {
    this.clearDetail();
    const revision = this.detailRevision;
    this.detailId = id;
    this.detailBusy.set(true);
    try {
      const item = await this.detailUseCase.execute(id);
      if (revision === this.detailRevision) this.selected.set(item);
    } catch (error: unknown) {
      if (revision === this.detailRevision) this.detailFailure.set(this.failure(error));
    } finally {
      if (revision === this.detailRevision) this.detailBusy.set(false);
    }
  }

  async retryDetail(): Promise<void> {
    if (this.detailId !== null) await this.select(this.detailId);
  }

  async create(input: CreateFormulaInput): Promise<Formula> {
    if (this.savingState())
      throw new FormulaError('BUSY', 'Vui lòng chờ yêu cầu hiện tại hoàn tất.');
    const context = this.contextVersion;
    this.savingState.set(true);
    this.saveFailure.set(null);
    try {
      const item = await this.createUseCase.execute(input);
      if (context === this.contextVersion) {
        this.clearDetail();
        this.selected.set(item);
        this.detailId = item.id;
        // Reload through the server so filtering follows database comparison rules.
        if (this.listEnabled) await this.load(this.code);
      }
      return item;
    } catch (error: unknown) {
      const failure = this.failure(error);
      if (context === this.contextVersion) this.saveFailure.set(failure);
      throw failure;
    } finally {
      this.savingState.set(false);
    }
  }

  clearCreateError(): void {
    this.saveFailure.set(null);
  }
  clearDetail(): void {
    ++this.detailRevision;
    this.detailId = null;
    this.selected.set(null);
    this.detailFailure.set(null);
    this.detailBusy.set(false);
  }
  invalidateList(): void {
    ++this.listRevision;
    this.listEnabled = false;
    this.items.set([]);
    this.listFailure.set(null);
    this.listBusy.set(false);
  }
  reset(): void {
    ++this.contextVersion;
    this.invalidateList();
    this.clearDetail();
    this.code = null;
    this.saveFailure.set(null);
  }
  private failure(error: unknown): FormulaError {
    return error instanceof FormulaError
      ? error
      : new FormulaError('UNKNOWN_ERROR', 'Đã có lỗi xảy ra. Vui lòng thử lại.');
  }
}
