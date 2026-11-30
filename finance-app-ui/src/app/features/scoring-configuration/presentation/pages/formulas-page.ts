import { Component, computed, effect, inject, OnDestroy, signal, untracked } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { FormulaError } from '../../domain/errors/formula-error';
import { CreateFormulaInput, Formula, MAX_FORMULA_VERSION } from '../../domain/models/formula';
import { FormulaDetails } from '../components/formula-details/formula-details';
import { FormulaForm } from '../components/formula-form/formula-form';
import { formulaImplementationLabel } from '../forms/formula.options';
import { formulaCodeFilter } from '../forms/formula.validators';
import { FormulasFacade } from '../state/formulas.facade';

@Component({
  selector: 'app-formulas-page',
  imports: [ReactiveFormsModule, FormulaDetails, FormulaForm],
  templateUrl: './formulas-page.html',
  styleUrl: './formulas-page.scss',
})
export class FormulasPage implements OnDestroy {
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly auth = inject(AuthFacade);
  private readonly builder = inject(FormBuilder).nonNullable;
  private readonly codeParam = toSignal(
    this.route.queryParamMap.pipe(map((params) => params.get('code'))),
    { initialValue: this.route.snapshot.queryParamMap.get('code') },
  );
  private destroyed = false;
  protected readonly data = inject(FormulasFacade);
  protected readonly filterForm = this.builder.group({ code: ['', formulaCodeFilter] });
  protected readonly filter = computed(() => {
    const raw = this.codeParam();
    return {
      code: raw?.trim() ?? null,
      valid: raw === null || (!!raw.trim() && [...raw.trim()].length <= 100),
    };
  });
  protected readonly mode = signal<'details' | 'create'>('details');
  protected readonly source = signal<Formula | null>(null);
  protected readonly initialVersion = signal(1);
  protected readonly formRevision = signal(0);
  protected readonly notification = signal<string | null>(null);
  protected readonly forbidden = computed(() => this.data.loadError()?.code === 'FORBIDDEN');
  protected readonly implementationLabel = formulaImplementationLabel;
  protected readonly nextVersion = computed(() => {
    const selected = this.data.formula();
    if (!selected) return null;
    const versions = this.data
      .formulas()
      .filter((item) => item.code === selected.code)
      .map((item) => item.version);
    const maximum = Math.max(selected.version, ...versions);
    return maximum < MAX_FORMULA_VERSION ? maximum + 1 : null;
  });

  constructor() {
    effect(() => {
      const filter = this.filter();
      untracked(() => {
        this.filterForm.reset({ code: this.codeParam() ?? '' });
        this.notification.set(null);
        if (this.mode() === 'details') this.data.clearDetail();
        if (filter.valid) void this.load(filter.code);
        else this.data.invalidateList();
      });
    });
  }
  ngOnDestroy(): void {
    this.destroyed = true;
    this.data.reset();
  }

  protected async applyFilter(): Promise<void> {
    if (this.data.saving()) return;
    this.filterForm.markAllAsTouched();
    if (this.filterForm.invalid) return;
    const code = this.filterForm.controls.code.value.trim() || null;
    if (this.filter().valid && code === this.filter().code) {
      await this.reload();
      return;
    }
    await this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { code },
      queryParamsHandling: 'merge',
    });
  }
  protected async clearFilter(): Promise<void> {
    if (this.data.saving()) return;
    this.filterForm.reset({ code: '' });
    if (this.filter().valid && this.filter().code === null) {
      await this.reload();
      return;
    }
    await this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { code: null },
      queryParamsHandling: 'merge',
    });
  }
  protected async reload(): Promise<void> {
    if (this.data.saving() || !this.filter().valid) return;
    await this.load(this.filter().code);
  }
  protected async select(formula: Formula): Promise<void> {
    if (this.data.saving()) return;
    this.mode.set('details');
    this.source.set(null);
    this.notification.set(null);
    await this.data.select(formula.id);
    await this.handleSessionError(this.data.detailError());
  }
  protected async retryDetail(): Promise<void> {
    await this.data.retryDetail();
    await this.handleSessionError(this.data.detailError());
  }

  protected startCreate(): void {
    if (this.data.saving() || this.forbidden()) return;
    this.data.clearCreateError();
    this.data.clearDetail();
    this.source.set(null);
    this.initialVersion.set(1);
    this.formRevision.update((value) => value + 1);
    this.mode.set('create');
    this.notification.set(null);
  }
  protected copyVersion(): void {
    const formula = this.data.formula(),
      version = this.nextVersion();
    if (!formula || version === null || this.data.saving() || this.forbidden()) return;
    this.data.clearCreateError();
    this.source.set(formula);
    this.initialVersion.set(version);
    this.formRevision.update((value) => value + 1);
    this.mode.set('create');
    this.notification.set(null);
  }
  protected cancelCreate(): void {
    if (this.data.saving()) return;
    this.mode.set('details');
    this.source.set(null);
    this.data.clearCreateError();
  }
  protected async save(input: CreateFormulaInput): Promise<void> {
    if (this.data.saving() || this.forbidden()) return;
    try {
      const created = await this.data.create(input);
      if (this.destroyed) return;
      await this.handleSessionError(this.data.loadError());
      if (this.destroyed) return;
      this.mode.set('details');
      this.source.set(null);
      const excluded =
        this.filter().valid &&
        !this.data.loading() &&
        !this.data.loadError() &&
        !this.data.formulas().some((item) => item.id === created.id);
      this.notification.set(
        'Đã tạo công thức ' +
          created.code +
          ' · phiên bản ' +
          created.version +
          '.' +
          (excluded ? ' Công thức mới không thuộc bộ lọc hiện tại.' : ''),
      );
    } catch (error: unknown) {
      await this.handleSessionError(error);
    }
  }
  private async load(code: string | null): Promise<void> {
    await this.data.load(code);
    await this.handleSessionError(this.data.loadError());
  }
  private async handleSessionError(error: unknown): Promise<void> {
    if (!this.destroyed && error instanceof FormulaError && error.code === 'SESSION_EXPIRED') {
      this.auth.invalidateSession();
      await this.router.navigate(['/auth/sign-in']);
    }
  }
}
