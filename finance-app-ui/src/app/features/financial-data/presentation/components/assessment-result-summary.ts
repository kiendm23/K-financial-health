import { Component, computed, input } from '@angular/core';
import { Assessment, AssessmentScoringResult } from '../../domain/assessment';
import { dateLabel } from '../../domain/financial-entry';
import { resultNumber } from './assessment-result-format';
import { AssessmentGradeBadge } from './assessment-grade-badge';

@Component({
  selector: 'app-assessment-result-summary',
  imports: [AssessmentGradeBadge],
  templateUrl: './assessment-result-summary.html',
  styleUrl: './assessment-result-summary.scss',
})
export class AssessmentResultSummary {
  readonly result = input.required<AssessmentScoringResult>();
  readonly assessment = input<Assessment | null>(null);
  readonly date = dateLabel;
  readonly number = resultNumber;
  readonly progress = computed(() => Math.min(100, Math.max(0, Number(this.result().totalScore))));
  readonly highest = computed(() => this.extreme(true));
  readonly lowest = computed(() => this.extreme(false));
  private extreme(highest: boolean): string {
    const rows = this.result().criteria;
    const score = (highest ? Math.max : Math.min)(...rows.map(row => Number(row.score)));
    return rows.filter(row => Number(row.score) === score).map(row => row.name).join(' · ');
  }
}
