import { Component, input, output } from '@angular/core';
import { ScoringRule } from '../../domain/models/scoring-rule';
import { ScoringRuleConfiguration } from './scoring-rule-configuration';
import { ruleTypeLabel } from '../forms/scoring-rule.options';

@Component({
  selector: 'app-scoring-rule-details',
  imports: [ScoringRuleConfiguration],
  templateUrl: './scoring-rule-details.html',
  styleUrl: './scoring-rule-details.scss',
})
export class ScoringRuleDetails {
  protected readonly typeLabel = ruleTypeLabel;
  readonly rule = input<ScoringRule | null>(null);
  readonly loading = input(false);
  readonly error = input<string | null>(null);
  readonly copyEnabled = input(false);
  readonly retry = output<void>();
  readonly copyVersion = output<void>();
}
