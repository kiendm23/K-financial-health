import { Component, computed, input } from '@angular/core';
import { ScoringRule } from '../../domain/models/scoring-rule';

@Component({
  selector: 'app-scoring-rule-configuration',
  templateUrl: './scoring-rule-configuration.html',
  styleUrl: './scoring-rule-configuration.scss',
})
export class ScoringRuleConfiguration {
  readonly rule = input.required<ScoringRule>();
  readonly unit = input<string | null>(null);
  protected readonly weights = computed(() => {
    const parameters = this.rule().parameters;
    return parameters && 'weights' in parameters
      ? Object.entries(parameters.weights).map(([code, weight]) => ({ code, weight }))
      : [];
  });
  protected readonly indicatorCode = computed(() => {
    const parameters = this.rule().parameters;
    return parameters && 'indicatorCode' in parameters ? parameters.indicatorCode : '';
  });
}
