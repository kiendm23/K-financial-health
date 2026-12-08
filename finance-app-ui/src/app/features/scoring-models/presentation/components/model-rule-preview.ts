import { Component, input } from '@angular/core';
import { ScoringRule } from '../../../scoring-rules/domain/models/scoring-rule';
import { ScoringRuleConfiguration } from '../../../scoring-rules/presentation/components/scoring-rule-configuration';

@Component({
  selector: 'app-model-rule-preview',
  imports: [ScoringRuleConfiguration],
  templateUrl: './model-rule-preview.html',
  styleUrl: './model-rule-preview.scss',
})
export class ModelRulePreview {
  readonly rule = input.required<ScoringRule>();
  readonly unit = input<string | null>(null);
}
