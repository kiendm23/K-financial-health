import { Component, effect, inject, signal, untracked } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { ModelVersionInput, ModelVersionStatus } from '../../domain/models/scoring-model';
import { ModelVersionForm } from '../components/model-version-form';
import { ScoringModelsFacade } from '../state/scoring-models.facade';
import { versionStatusLabel } from '../state/version-status-label';

@Component({
  selector: 'app-model-versions-page',
  imports: [DatePipe, ModelVersionForm],
  providers: [ScoringModelsFacade],
  templateUrl: './model-versions-page.html',
  styleUrls: ['../styles/model-common.scss', './model-versions-page.scss'],
})
export class ModelVersionsPage {
  private readonly router = inject(Router);
  private readonly auth = inject(AuthFacade);
  protected readonly data = inject(ScoringModelsFacade);
  protected readonly creating = signal(false);
  protected readonly status = signal<ModelVersionStatus | null>(null);
  protected readonly statusLabel = versionStatusLabel;

  constructor() {
    effect(() => {
      const status = this.status();
      untracked(() => {
        void this.data.loadVersions(status);
      });
    });
    effect(() => {
      if (this.data.sessionExpired())
        untracked(() => {
          this.auth.invalidateSession();
          void this.router.navigate(['/auth/sign-in']);
        });
    });
  }
  protected changeStatus(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    if (!this.data.saving() && ['DRAFT', 'PUBLISHED', 'RETIRED', ''].includes(value))
      this.status.set(value ? (value as ModelVersionStatus) : null);
  }
  protected startCreate(): void {
    if (this.data.saving() || this.data.forbidden()) return;
    this.data.clearFeedback();
    this.creating.set(true);
  }
  protected async create(input: ModelVersionInput): Promise<void> {
    const item = await this.data.createVersion(input);
    if (item) await this.router.navigate(['/admin/model-versions', item.id]);
  }
  protected async open(id: number): Promise<void> {
    if (!this.data.saving()) await this.router.navigate(['/admin/model-versions', id]);
  }
}
