import { inject, Injectable, signal } from '@angular/core';
import { CreateCriterionUseCase } from '../../application/use-cases/create-criterion.use-case';
import { ListCriteriaUseCase } from '../../application/use-cases/list-criteria.use-case';
import { CriteriaError } from '../../domain/errors/criteria-error';
import { ActivationStatus, Criterion, CreateCriterionInput } from '../../domain/models/criterion';

@Injectable()
export class CriteriaFacade {
  private readonly listCriteria = inject(ListCriteriaUseCase);
  private readonly createCriterion = inject(CreateCriterionUseCase);
  private readonly items = signal<readonly Criterion[]>([]);
  private readonly loadingState = signal(false);
  private readonly savingState = signal(false);
  private readonly listFailure = signal<CriteriaError | null>(null);
  private readonly saveFailure = signal<CriteriaError | null>(null);
  private currentStatus: ActivationStatus | null = null;
  private revision = 0;
  private contextVersion = 0;

  readonly criteria = this.items.asReadonly();
  readonly loading = this.loadingState.asReadonly();
  readonly saving = this.savingState.asReadonly();
  readonly loadError = this.listFailure.asReadonly();
  readonly createError = this.saveFailure.asReadonly();

  async load(status: ActivationStatus | null = null): Promise<void> {
    const revision = ++this.revision;
    this.currentStatus = status;
    this.loadingState.set(true);
    this.listFailure.set(null);
    this.items.set([]);
    try {
      const items = await this.listCriteria.execute(status);
      // Only the latest filter request may update the visible list.
      if (revision === this.revision) this.items.set(this.sorted(items));
    } catch (error: unknown) {
      if (revision === this.revision) this.listFailure.set(this.failure(error));
    } finally {
      if (revision === this.revision) this.loadingState.set(false);
    }
  }

  async create(input: CreateCriterionInput): Promise<Criterion> {
    if (this.loadingState() || this.savingState()) {
      throw new CriteriaError('BUSY', 'Vui lòng chờ yêu cầu hiện tại hoàn tất.');
    }
    const contextVersion = this.contextVersion;
    this.savingState.set(true);
    this.saveFailure.set(null);
    try {
      const created = await this.createCriterion.execute(input);
      if (contextVersion === this.contextVersion) {
        if (this.loadingState()) {
          // A browser history change can start a new filter while POST is pending.
          await this.load(this.currentStatus);
        } else {
          this.items.update((items) => {
            const retained = items.filter((item) => item.id !== created.id);
            return this.sorted(
              this.currentStatus === null || created.status === this.currentStatus
                ? [...retained, created]
                : retained,
            );
          });
        }
      }
      return created;
    } catch (error: unknown) {
      const failure = this.failure(error);
      if (contextVersion === this.contextVersion) this.saveFailure.set(failure);
      throw failure;
    } finally {
      this.savingState.set(false);
    }
  }

  clearCreateError(): void {
    this.saveFailure.set(null);
  }

  reset(): void {
    ++this.revision;
    ++this.contextVersion;
    this.currentStatus = null;
    this.items.set([]);
    this.loadingState.set(false);
    this.listFailure.set(null);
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
