import {
  Component,
  computed,
  effect,
  ElementRef,
  inject,
  OnDestroy,
  signal,
  untracked,
  viewChild,
} from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { CriteriaError } from '../../domain/errors/criteria-error';
import { ActivationStatus, Criterion, CreateCriterionInput } from '../../domain/models/criterion';
import { CriterionPanel } from '../components/criterion-panel/criterion-panel';
import { CriteriaStatusFilter } from '../components/criteria-status-filter/criteria-status-filter';
import { ModelToolbar } from '../components/model-toolbar/model-toolbar';
import { CriteriaFacade } from '../state/criteria.facade';

@Component({
  selector: 'app-criteria-page',
  imports: [CriterionPanel, CriteriaStatusFilter, ModelToolbar],
  templateUrl: './criteria-page.html',
  styleUrl: './criteria-page.scss',
})
export class CriteriaPage implements OnDestroy {
  private readonly auth = inject(AuthFacade);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly addButton = viewChild<ElementRef<HTMLButtonElement>>('addButton');
  private readonly statusParam = toSignal(
    this.route.queryParamMap.pipe(map((params) => params.get('status'))),
    { initialValue: this.route.snapshot.queryParamMap.get('status') },
  );
  private destroyed = false;
  protected readonly data = inject(CriteriaFacade);
  protected readonly panelOpen = signal(true);
  protected readonly panelMode = signal<'create' | 'details'>('create');
  protected readonly selected = signal<Criterion | null>(null);
  protected readonly notification = signal<string | null>(null);
  protected readonly existingCodes = computed(() => this.data.criteria().map((item) => item.code));
  protected readonly busy = computed(() => this.data.loading() || this.data.saving());
  protected readonly forbidden = computed(() => this.data.loadError()?.code === 'FORBIDDEN');
  protected readonly filter = computed<{ status: ActivationStatus | null; valid: boolean }>(() => {
    const raw = this.statusParam();
    if (raw === null || raw === '') return { status: null, valid: true };
    if (raw === 'ACTIVE' || raw === 'INACTIVE') return { status: raw, valid: true };
    return { status: null, valid: false };
  });

  constructor() {
    effect(() => {
      const filter = this.filter();
      untracked(() => {
        this.notification.set(null);
        this.selected.set(null);
        if (this.panelMode() === 'details') {
          this.panelOpen.set(false);
          this.panelMode.set('create');
        }
        if (filter.valid) {
          void this.load(filter.status);
        } else {
          this.data.reset();
        }
      });
    });
  }

  ngOnDestroy(): void {
    this.destroyed = true;
    this.data.reset();
  }

  protected async changeStatus(status: ActivationStatus | null): Promise<void> {
    if (this.data.saving()) return;
    await this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { status },
      queryParamsHandling: 'merge',
    });
  }

  protected async reload(): Promise<void> {
    if (this.busy() || !this.filter().valid) return;
    this.notification.set(null);
    await this.load(this.filter().status);
  }

  protected startCreate(): void {
    if (this.busy() || this.forbidden() || !this.filter().valid) return;
    this.notification.set(null);
    this.data.clearCreateError();
    this.selected.set(null);
    this.panelMode.set('create');
    this.panelOpen.set(true);
  }

  protected showCriterion(criterion: Criterion): void {
    if (this.data.saving()) return;
    this.notification.set(null);
    this.data.clearCreateError();
    this.selected.set(criterion);
    this.panelMode.set('details');
    this.panelOpen.set(true);
  }

  protected statusLabel(status: ActivationStatus | null | undefined): string {
    switch (status) {
      case 'ACTIVE':
        return 'Hoạt động';
      case 'INACTIVE':
        return 'Ngừng hoạt động';
      default:
        return 'Chưa có thông tin';
    }
  }

  protected closePanel(): void {
    if (this.data.saving()) return;
    this.panelOpen.set(false);
    this.data.clearCreateError();
    this.addButton()?.nativeElement.focus();
  }

  protected async save(input: CreateCriterionInput): Promise<void> {
    if (this.busy() || this.forbidden() || !this.filter().valid) return;
    try {
      const created = await this.data.create(input);
      if (this.destroyed || !this.filter().valid) return;
      await this.handleSessionError(this.data.loadError());
      if (this.destroyed) return;
      this.selected.set(created);
      this.panelMode.set('details');
      const outsideFilter =
        this.filter().status !== null && created.status !== this.filter().status;
      this.notification.set(
        'Đã thêm tiêu chí ' +
          created.code +
          '.' +
          (outsideFilter ? ' Tiêu chí mới không thuộc bộ lọc hiện tại.' : ''),
      );
    } catch (error: unknown) {
      await this.handleSessionError(error);
    }
  }

  private async load(status: ActivationStatus | null): Promise<void> {
    await this.data.load(status);
    if (this.destroyed) return;
    await this.handleSessionError(this.data.loadError());
    const selected = this.selected();
    if (selected && !this.data.loadError()) {
      const current = this.data.criteria().find((item) => item.id === selected.id);
      this.selected.set(current ?? null);
      if (!current) this.panelOpen.set(false);
    }
  }

  private async handleSessionError(error: unknown): Promise<void> {
    if (!this.destroyed && error instanceof CriteriaError && error.code === 'SESSION_EXPIRED') {
      this.auth.invalidateSession();
      await this.router.navigate(['/auth/sign-in']);
    }
  }
}
