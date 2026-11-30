import { Component, computed, effect, inject, signal, untracked } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import {
  ModelCriterion,
  ModelIndicator,
  ModelIndicatorInput,
  ModelVersionInput,
} from '../../domain/models/scoring-model';
import { ModelIndicatorEditor } from '../components/model-indicator-editor';
import { ModelVersionForm } from '../components/model-version-form';
import { ScoringModelsFacade } from '../state/scoring-models.facade';
import { versionStatusLabel } from '../state/version-status-label';

@Component({
  selector: 'app-draft-model-page',
  imports: [RouterLink, ReactiveFormsModule, ModelVersionForm, ModelIndicatorEditor],
  providers: [ScoringModelsFacade],
  templateUrl: './draft-model-page.html',
  styleUrls: ['../styles/model-common.scss', './draft-model-page.scss'],
})
export class DraftModelPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthFacade);
  private readonly routeId = toSignal(
    this.route.paramMap.pipe(map((params) => params.get('versionId'))),
    {
      initialValue: this.route.snapshot.paramMap.get('versionId'),
    },
  );
  protected readonly data = inject(ScoringModelsFacade);
  protected readonly invalidId = signal(false);
  protected readonly editingMetadata = signal(false);
  protected readonly chooserOpen = signal(false);
  protected readonly editor = signal<'add' | 'details' | null>(null);
  protected readonly selectedLink = signal<ModelIndicator | null>(null);
  protected readonly weight = new FormControl('', { nonNullable: true });
  protected readonly statusLabel = versionStatusLabel;
  protected readonly versionInList = computed(() =>
    this.data.versions().some((item) => item.id === this.data.version()?.id),
  );
  protected readonly canAddIndicator = computed(
    () =>
      this.data.editable() &&
      !this.data.forbidden() &&
      this.data.selectedCriterion()?.criterionStatus === 'ACTIVE' &&
      !this.data.busy() &&
      !this.data.catalogLoading() &&
      !this.data.selectionError() &&
      !this.data.catalogError() &&
      !this.data.indicatorCatalogError(),
  );
  protected readonly editorUnavailable = computed(
    () =>
      this.data.catalogLoading() ||
      !!this.data.catalogError() ||
      !!this.data.selectionError() ||
      (this.editor() === 'add' && !!this.data.indicatorCatalogError()),
  );

  constructor() {
    void this.data.loadVersions(null);
    effect(() => {
      const raw = this.routeId();
      untracked(() => {
        this.closeEditors();
        this.chooserOpen.set(false);
        const id = Number(raw);
        const valid = raw !== null && /^[1-9]\d*$/.test(raw) && Number.isSafeInteger(id);
        this.invalidId.set(!valid);
        if (valid) void this.data.openVersion(id);
      });
    });
    effect(() => {
      const criterion = this.data.selectedCriterion();
      this.weight.reset(criterion?.weight?.toString() ?? '');
    });
    effect(() => {
      if (this.data.sessionExpired())
        untracked(() => {
          this.auth.invalidateSession();
          void this.router.navigate(['/auth/sign-in']);
        });
    });
  }
  protected reload(): void {
    const id = this.data.version()?.id ?? Number(this.routeId());
    if (this.data.busy() || !Number.isSafeInteger(id) || id <= 0) return;
    this.closeEditors();
    this.chooserOpen.set(false);
    void this.data.loadVersions(null);
    void this.data.openVersion(id);
  }
  protected changeVersion(event: Event): void {
    if (this.data.busy()) return;
    const id = Number((event.target as HTMLSelectElement).value);
    if (Number.isSafeInteger(id) && id > 0)
      void this.router.navigate(['/admin/model-versions', id]);
  }
  protected choose(criterion: ModelCriterion): void {
    if (this.data.saving()) return;
    this.editor.set(null);
    this.selectedLink.set(null);
    this.data.clearFeedback();
    void this.data.selectCriterion(criterion.id);
  }
  protected async addCriterion(id: number): Promise<void> {
    if (await this.data.addCriterion(id)) {
      this.chooserOpen.set(false);
      this.selectedLink.set(null);
      if (!this.data.selectionError()) this.editor.set('add');
    }
  }
  protected async removeCriterion(): Promise<void> {
    if (await this.data.removeCriterion()) this.editor.set(null);
  }
  protected openAddIndicator(): void {
    if (!this.canAddIndicator()) return;
    this.data.clearFeedback();
    this.selectedLink.set(null);
    this.editor.set('add');
  }
  protected showLink(item: ModelIndicator): void {
    if (this.data.busy()) return;
    this.data.clearFeedback();
    this.selectedLink.set(item);
    this.editor.set('details');
  }
  protected async saveLink(input: ModelIndicatorInput): Promise<void> {
    if (await this.data.saveIndicator(input, this.selectedLink())) {
      this.editor.set(null);
      this.selectedLink.set(null);
    }
  }
  protected async removeLink(item: ModelIndicator): Promise<void> {
    if ((await this.data.removeIndicator(item)) && this.selectedLink()?.id === item.id) {
      this.editor.set(null);
      this.selectedLink.set(null);
    }
  }
  protected async saveMetadata(input: ModelVersionInput): Promise<void> {
    if (await this.data.saveVersion(input)) {
      this.editingMetadata.set(false);
      void this.data.loadVersions(null);
    }
  }
  protected closeEditors(): void {
    this.editingMetadata.set(false);
    this.editor.set(null);
    this.selectedLink.set(null);
  }
}
