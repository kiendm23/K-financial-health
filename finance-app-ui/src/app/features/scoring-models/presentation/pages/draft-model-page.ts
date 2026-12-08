import {
  afterNextRender,
  Component,
  computed,
  DestroyRef,
  effect,
  ElementRef,
  inject,
  Injector,
  signal,
  untracked,
} from '@angular/core';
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
import { ModelCriterionRule } from '../components/model-criterion-rule';
import { ScoringModelsFacade } from '../state/scoring-models.facade';
import { versionStatusLabel } from '../state/version-status-label';
import { ModelValidationPanel } from '../components/model-validation-panel';
import { ModelConfigurationIssue } from '../../domain/models/model-validation';
import { modelValidationTarget } from '../state/model-validation-target';

@Component({
  selector: 'app-draft-model-page',
  imports: [
    RouterLink,
    ReactiveFormsModule,
    ModelVersionForm,
    ModelIndicatorEditor,
    ModelCriterionRule,
    ModelValidationPanel,
  ],
  providers: [ScoringModelsFacade],
  templateUrl: './draft-model-page.html',
  styleUrls: ['../styles/model-common.scss', './draft-model-page.scss'],
})
export class DraftModelPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthFacade);
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly injector = inject(Injector);
  private navigationRevision = 0;
  private readonly routeId = toSignal(
    this.route.paramMap.pipe(map((params) => params.get('versionId'))),
    {
      initialValue: this.route.snapshot.paramMap.get('versionId'),
    },
  );
  protected readonly data = inject(ScoringModelsFacade);
  protected readonly invalidId = signal(false);
  protected readonly validationNavigationError = signal<string | null>(null);
  protected readonly editingMetadata = signal(false);
  protected readonly chooserOpen = signal(false);
  protected readonly editor = signal<'add' | 'details' | null>(null);
  protected readonly selectedLink = signal<ModelIndicator | null>(null);
  protected readonly weight = new FormControl('', { nonNullable: true });
  private readonly weightKey = computed(() => {
    const criterion = this.data.selectedCriterion();
    return criterion ? criterion.id + ':' + criterion.weight : '';
  });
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
    inject(DestroyRef).onDestroy(() => {
      ++this.navigationRevision;
    });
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
      this.weightKey();
      untracked(() => this.weight.reset(this.data.selectedCriterion()?.weight?.toString() ?? ''));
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
    ++this.navigationRevision;
    const id = Number((event.target as HTMLSelectElement).value);
    if (Number.isSafeInteger(id) && id > 0)
      void this.router.navigate(['/admin/model-versions', id]);
  }
  protected choose(criterion: ModelCriterion): void {
    if (this.data.saving()) return;
    ++this.navigationRevision;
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
    ++this.navigationRevision;
    this.data.clearFeedback();
    this.selectedLink.set(null);
    this.editor.set('add');
  }
  protected showLink(item: ModelIndicator): void {
    if (this.data.busy()) return;
    ++this.navigationRevision;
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
    ++this.navigationRevision;
    this.validationNavigationError.set(null);
    this.editingMetadata.set(false);
    this.editor.set(null);
    this.selectedLink.set(null);
  }
  protected validate(): void {
    this.validationNavigationError.set(null);
    const id = Number(this.routeId());
    if (!this.invalidId() && Number.isSafeInteger(id) && id > 0) void this.data.validate(id);
  }
  protected async locateValidationIssue(issue: ModelConfigurationIssue): Promise<void> {
    if (this.data.busy() || this.data.validating()) return;
    const target = modelValidationTarget(issue, this.data.criteria());
    if (!target) {
      this.validationNavigationError.set(
        'Không tìm thấy cấu hình tương ứng. Hãy làm mới phiên bản rồi kiểm tra lại.',
      );
      return;
    }
    this.closeEditors();
    this.chooserOpen.set(false);
    const revision = this.navigationRevision,
      versionId = this.data.version()?.id;
    const editable = this.data.editable() && !this.data.forbidden();
    if (target.kind === 'version') {
      const fields: Readonly<Record<string, string>> = {
        versionCode: '#version-code',
        name: '#version-name',
        description: '#version-description',
      };
      const canEditField = editable && Object.hasOwn(fields, issue.field);
      if (canEditField) this.editingMetadata.set(true);
      this.focusValidationTarget(canEditField ? fields[issue.field] : '.version-toolbar');
      return;
    }
    if (
      target.kind === 'addCriterion' ||
      (target.kind === 'weights' && target.criterionId === null)
    ) {
      if (editable) this.chooserOpen.set(true);
      this.focusValidationTarget(
        '#model-criteria-panel .catalog-option button',
        '#model-criteria-panel',
      );
      return;
    }
    if (target.criterionId === null) return;
    if (this.data.selectedCriterion()?.id !== target.criterionId || this.data.selectionError())
      await this.data.selectCriterion(target.criterionId);
    if (
      revision !== this.navigationRevision ||
      versionId !== this.data.version()?.id ||
      this.data.selectedCriterion()?.id !== target.criterionId
    )
      return;
    if (this.data.selectionError()) {
      this.focusValidationTarget('#criterion-title');
      return;
    }
    if (target.kind === 'addIndicator') {
      if (editable && this.data.selectedCriterion()?.criterionStatus === 'ACTIVE')
        this.editor.set('add');
      this.focusValidationTarget('#model-indicator', '#criterion-title');
    } else if (target.kind === 'indicator') {
      const selected = this.data.indicators().find((row) => row.id === target.indicatorId);
      if (!selected) {
        this.validationNavigationError.set(
          'Cấu hình đặc trưng đã thay đổi. Hãy làm mới phiên bản rồi kiểm tra lại.',
        );
        return;
      }
      this.selectedLink.set(selected);
      this.editor.set('details');
      const selector = issue.field.includes('scoringRule')
        ? '#model-scoring-rule'
        : issue.field.startsWith('formula')
          ? '#model-formula'
          : '#model-indicator';
      this.focusValidationTarget(selector, 'app-model-indicator-editor');
    } else {
      const selector =
        target.kind === 'weights' || issue.field === 'weight'
          ? '#criterion-weight'
          : issue.field.startsWith('scoringRule')
            ? '#criterion-scoring-rule'
            : '#criterion-title';
      this.focusValidationTarget(selector);
    }
  }
  private focusValidationTarget(selector: string, fallback = '#criterion-title'): void {
    const revision = this.navigationRevision;
    afterNextRender(
      () => {
        if (revision !== this.navigationRevision || !this.host.nativeElement.isConnected) return;
        const element =
          this.host.nativeElement.querySelector<HTMLElement>(selector) ??
          this.host.nativeElement.querySelector<HTMLElement>(fallback);
        element?.scrollIntoView({ block: 'nearest' });
        if (element?.matches('input, select, textarea, button, a'))
          element.focus({ preventScroll: true });
      },
      { injector: this.injector },
    );
  }
}
