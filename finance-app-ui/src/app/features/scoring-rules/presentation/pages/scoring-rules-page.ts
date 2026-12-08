import { Component, computed, effect, inject, signal, untracked } from '@angular/core';
import { Router } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import {
  CreateScoringRuleInput,
  MAX_RULE_VERSION,
  ScoringRule,
} from '../../domain/models/scoring-rule';
import { ScoringRuleForm } from '../components/scoring-rule-form';
import { ScoringRuleDetails } from '../components/scoring-rule-details';
import { ScoringRulesFacade } from '../state/scoring-rules.facade';
import { ruleTypeLabel } from '../forms/scoring-rule.options';

@Component({
  selector: 'app-scoring-rules-page',
  imports: [ScoringRuleForm, ScoringRuleDetails],
  providers: [ScoringRulesFacade],
  templateUrl: './scoring-rules-page.html',
  styleUrl: './scoring-rules-page.scss',
})
export class ScoringRulesPage {
  protected readonly typeLabel = ruleTypeLabel;
  private readonly auth = inject(AuthFacade);
  private readonly router = inject(Router);
  protected readonly data = inject(ScoringRulesFacade);
  protected readonly mode = signal<'details' | 'create'>('details');
  protected readonly source = signal<ScoringRule | null>(null);
  protected readonly initialVersion = signal(1);
  protected readonly formRevision = signal(0);
  protected readonly notification = signal<string | null>(null);
  protected readonly nextVersion = computed(() => {
    const selected = this.data.rule();
    if (!selected || this.data.loading() || this.data.loadError()) return null;
    const maximum = Math.max(
      selected.version,
      ...this.data
        .rules()
        .filter((item) => item.code === selected.code)
        .map((item) => item.version),
    );
    return maximum < MAX_RULE_VERSION ? maximum + 1 : null;
  });
  constructor() {
    void this.data.load();
    effect(() => {
      if (this.data.sessionExpired())
        untracked(() => {
          this.auth.invalidateSession();
          void this.router.navigate(['/auth/sign-in']);
        });
    });
  }
  protected reload(): void {
    if (!this.data.saving() && !this.data.loading()) void this.data.load();
  }
  protected select(item: ScoringRule): void {
    if (this.data.saving()) return;
    this.mode.set('details');
    this.source.set(null);
    this.notification.set(null);
    this.data.clearCreateError();
    void this.data.select(item.id);
  }
  protected startCreate(): void {
    if (this.data.saving() || this.data.forbidden()) return;
    this.data.clearCreateError();
    this.data.clearDetail();
    this.source.set(null);
    this.initialVersion.set(1);
    this.notification.set(null);
    this.formRevision.update((v) => v + 1);
    this.mode.set('create');
  }
  protected copyVersion(): void {
    const source = this.data.rule(),
      version = this.nextVersion();
    if (!source || version === null || this.data.saving() || this.data.forbidden()) return;
    this.data.clearCreateError();
    this.notification.set(null);
    this.source.set(source);
    this.initialVersion.set(version);
    this.formRevision.update((v) => v + 1);
    this.mode.set('create');
  }
  protected cancelCreate(): void {
    if (this.data.saving()) return;
    this.mode.set('details');
    this.source.set(null);
    this.data.clearCreateError();
  }
  protected async save(input: CreateScoringRuleInput): Promise<void> {
    const item = await this.data.create(input);
    if (!item) return;
    this.mode.set('details');
    this.source.set(null);
    this.notification.set('Đã tạo quy tắc ' + item.code + ' · phiên bản ' + item.version + '.');
  }
}
