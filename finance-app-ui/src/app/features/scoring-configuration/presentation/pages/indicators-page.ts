import {
  Component,
  computed,
  effect,
  ElementRef,
  inject,
  OnDestroy,
  OnInit,
  signal,
  untracked,
  viewChild,
} from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { IndicatorError } from '../../domain/errors/indicator-error';
import { CreateIndicatorInput, Indicator } from '../../domain/models/indicator';
import { CriterionSelector } from '../components/criterion-selector/criterion-selector';
import { IndicatorPanel } from '../components/indicator-panel/indicator-panel';
import { IndicatorsFacade } from '../state/indicators.facade';

@Component({
  selector: 'app-indicators-page',
  imports: [RouterLink, CriterionSelector, IndicatorPanel],
  templateUrl: './indicators-page.html',
  styleUrl: './indicators-page.scss',
})
export class IndicatorsPage implements OnInit, OnDestroy {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthFacade);
  private readonly addButton = viewChild<ElementRef<HTMLButtonElement>>('addButton');
  private readonly criterionParam = toSignal(
    this.route.queryParamMap.pipe(map((params) => params.get('criterionId'))),
    { initialValue: this.route.snapshot.queryParamMap.get('criterionId') },
  );
  private destroyed = false;
  protected readonly data = inject(IndicatorsFacade);
  protected readonly selectedCriterion = computed(() => {
    const id = this.criterionParam();
    return id === null
      ? (this.data.criteria()[0] ?? null)
      : (this.data.criteria().find((item) => String(item.id) === id) ?? null);
  });
  protected readonly busy = computed(
    () => this.data.criteriaLoading() || this.data.loading() || this.data.saving(),
  );
  protected readonly blocked = computed(() =>
    [this.data.loadError()?.code, this.data.createError()?.code].some(
      (code) => code === 'FORBIDDEN' || code === 'CRITERION_NOT_FOUND',
    ),
  );
  protected readonly panelOpen = signal(true);
  protected readonly panelMode = signal<'create' | 'details'>('create');
  protected readonly selected = signal<Indicator | null>(null);
  protected readonly notification = signal<string | null>(null);
  protected readonly existingCodes = computed(() =>
    this.data.indicators().map((item) => item.code),
  );

  constructor() {
    effect(() => {
      const criterion = this.selectedCriterion();
      untracked(() => {
        this.panelOpen.set(true);
        this.panelMode.set('create');
        this.selected.set(null);
        this.notification.set(null);
        void this.loadIndicators(criterion?.id ?? null);
      });
    });
  }

  ngOnInit(): void {
    void this.reloadCriteria();
  }
  ngOnDestroy(): void {
    this.destroyed = true;
    this.data.reset();
  }

  protected async reloadCriteria(): Promise<void> {
    if (this.data.saving() || this.data.criteriaLoading()) return;
    await this.data.loadCriteria();
    await this.handleSessionError(this.data.criteriaError());
  }

  protected async selectCriterion(id: number): Promise<void> {
    if (this.data.saving() || this.selectedCriterion()?.id === id) return;
    await this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { criterionId: id },
      queryParamsHandling: 'merge',
    });
  }

  protected async reloadIndicators(): Promise<void> {
    if (this.busy()) return;
    this.notification.set(null);
    this.selected.set(null);
    this.panelMode.set('create');
    await this.loadIndicators(this.selectedCriterion()?.id ?? null);
  }

  protected startCreate(): void {
    if (this.busy() || this.blocked()) return;
    this.notification.set(null);
    this.data.clearCreateError();
    this.selected.set(null);
    this.panelMode.set('create');
    this.panelOpen.set(true);
  }

  protected showIndicator(indicator: Indicator): void {
    if (this.data.saving()) return;
    this.notification.set(null);
    this.data.clearCreateError();
    this.selected.set(indicator);
    this.panelMode.set('details');
    this.panelOpen.set(true);
  }

  protected closePanel(): void {
    if (this.busy()) return;
    this.panelOpen.set(false);
    this.data.clearCreateError();
    this.addButton()?.nativeElement.focus();
  }

  protected async save(input: CreateIndicatorInput): Promise<void> {
    const criterion = this.selectedCriterion();
    if (!criterion || this.busy() || this.blocked()) return;
    try {
      const created = await this.data.create(criterion.id, input);
      if (this.destroyed || this.selectedCriterion()?.id !== criterion.id) return;
      this.selected.set(created);
      this.panelMode.set('details');
      this.notification.set('Đã thêm đặc trưng ' + created.code + '.');
    } catch (error: unknown) {
      await this.handleSessionError(error);
    }
  }

  private async loadIndicators(criterionId: number | null): Promise<void> {
    await this.data.load(criterionId);
    await this.handleSessionError(this.data.loadError());
  }

  private async handleSessionError(error: unknown): Promise<void> {
    if (!this.destroyed && error instanceof IndicatorError && error.code === 'SESSION_EXPIRED') {
      this.auth.invalidateSession();
      await this.router.navigate(['/auth/sign-in']);
    }
  }
}
