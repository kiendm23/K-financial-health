import { inject, Injectable, signal } from '@angular/core';
import { CreateCriterionUseCase } from '../../application/use-cases/create-criterion.use-case';
import { ListCriteriaUseCase } from '../../application/use-cases/list-criteria.use-case';
import { CriteriaError } from '../../domain/errors/criteria-error';
import { Criterion, CreateCriterionInput } from '../../domain/models/criterion';

@Injectable()
export class CriteriaFacade {
  private readonly listCriteria = inject(ListCriteriaUseCase);
  private readonly createCriterion = inject(CreateCriterionUseCase);
  private readonly items = signal<readonly Criterion[]>([]);
  private readonly loadingState = signal(false);
  private readonly savingState = signal(false);
  private readonly listFailure = signal<CriteriaError | null>(null);
  private readonly saveFailure = signal<CriteriaError | null>(null);

  readonly criteria = this.items.asReadonly();
  readonly loading = this.loadingState.asReadonly();
  readonly saving = this.savingState.asReadonly();
  readonly loadError = this.listFailure.asReadonly();
  readonly createError = this.saveFailure.asReadonly();

  async load(): Promise<void> {
    if (this.loadingState() || this.savingState()) {
      return;
    }
    this.loadingState.set(true);
    this.listFailure.set(null);
    this.items.set([]);
    try {
      this.items.set(this.sorted(await this.listCriteria.execute()));
    } catch (error: unknown) {
      this.listFailure.set(this.failure(error));
    } finally {
      this.loadingState.set(false);
    }
  }

  async create(input: CreateCriterionInput): Promise<Criterion> {
    if (this.loadingState() || this.savingState()) {
      throw new CriteriaError('BUSY', 'Vui lòng chờ yêu cầu hiện tại hoàn tất.');
    }
    this.savingState.set(true);
    this.saveFailure.set(null);
    try {
      const created = await this.createCriterion.execute(input);
      this.items.update((items) =>
        this.sorted([...items.filter((item) => item.id !== created.id), created]),
      );
      return created;
    } catch (error: unknown) {
      const failure = this.failure(error);
      this.saveFailure.set(failure);
      throw failure;
    } finally {
      this.savingState.set(false);
    }
  }

  clearCreateError(): void {
    this.saveFailure.set(null);
  }

  private sorted(items: readonly Criterion[]): readonly Criterion[] {
    return [...items].sort((a, b) => a.code.localeCompare(b.code, 'vi', { numeric: true }));
  }

  private failure(error: unknown): CriteriaError {
    return error instanceof CriteriaError
      ? error
      : new CriteriaError('UNKNOWN_ERROR', 'Đã có lỗi xảy ra. Vui lòng thử lại.');
  }
}
