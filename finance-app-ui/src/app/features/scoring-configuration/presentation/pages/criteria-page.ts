import { Component, computed, ElementRef, inject, OnInit, signal, viewChild } from '@angular/core';
import { Router } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { CriteriaError } from '../../domain/errors/criteria-error';
import { Criterion, CreateCriterionInput } from '../../domain/models/criterion';
import { CriterionPanel } from '../components/criterion-panel/criterion-panel';
import { ModelToolbar } from '../components/model-toolbar/model-toolbar';
import { CriteriaFacade } from '../state/criteria.facade';

@Component({
  selector: 'app-criteria-page',
  imports: [CriterionPanel, ModelToolbar],
  templateUrl: './criteria-page.html',
  styleUrl: './criteria-page.scss',
})
export class CriteriaPage implements OnInit {
  private readonly auth = inject(AuthFacade);
  private readonly router = inject(Router);
  private readonly addButton = viewChild<ElementRef<HTMLButtonElement>>('addButton');
  protected readonly data = inject(CriteriaFacade);
  protected readonly panelOpen = signal(true);
  protected readonly panelMode = signal<'create' | 'details'>('create');
  protected readonly selected = signal<Criterion | null>(null);
  protected readonly notification = signal<string | null>(null);
  protected readonly existingCodes = computed(() => this.data.criteria().map((item) => item.code));
  protected readonly busy = computed(() => this.data.loading() || this.data.saving());
  protected readonly forbidden = computed(() => this.data.loadError()?.code === 'FORBIDDEN');

  ngOnInit(): void {
    void this.reload();
  }

  protected async reload(): Promise<void> {
    if (this.busy()) {
      return;
    }
    this.notification.set(null);
    await this.data.load();
    await this.handleSessionError(this.data.loadError());
    const selected = this.selected();
    if (selected && !this.data.loadError()) {
      const current = this.data.criteria().find((item) => item.id === selected.id);
      this.selected.set(current ?? null);
      if (!current) {
        this.panelOpen.set(false);
      }
    }
  }

  protected startCreate(): void {
    if (this.busy() || this.forbidden()) {
      return;
    }
    this.notification.set(null);
    this.data.clearCreateError();
    this.selected.set(null);
    this.panelMode.set('create');
    this.panelOpen.set(true);
  }

  protected showCriterion(criterion: Criterion): void {
    if (this.data.saving()) {
      return;
    }
    this.notification.set(null);
    this.data.clearCreateError();
    this.selected.set(criterion);
    this.panelMode.set('details');
    this.panelOpen.set(true);
  }

  protected closePanel(): void {
    if (this.data.saving()) {
      return;
    }
    this.panelOpen.set(false);
    this.data.clearCreateError();
    this.addButton()?.nativeElement.focus();
  }

  protected async save(input: CreateCriterionInput): Promise<void> {
    if (this.busy() || this.forbidden()) {
      return;
    }
    try {
      const created = await this.data.create(input);
      this.selected.set(created);
      this.panelMode.set('details');
      this.notification.set('Đã thêm tiêu chí ' + created.code + '.');
    } catch (error: unknown) {
      await this.handleSessionError(error);
    }
  }

  private async handleSessionError(error: unknown): Promise<void> {
    if (error instanceof CriteriaError && error.code === 'SESSION_EXPIRED') {
      this.auth.invalidateSession();
      await this.router.navigate(['/auth/sign-in']);
    }
  }
}
