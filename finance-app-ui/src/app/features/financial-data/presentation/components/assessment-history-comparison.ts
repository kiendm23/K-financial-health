import { Component, input, output } from '@angular/core';
import { AssessmentComparison } from '../../domain/assessment-history';
import { historyChange, historyPeriod } from './assessment-history-format';
import { resultNumber } from './assessment-result-format';
import { FinanceIcon } from './finance-icon';

@Component({
  selector: 'app-assessment-history-comparison',
  imports: [FinanceIcon],
  templateUrl: './assessment-history-comparison.html',
  styleUrl: './assessment-history-comparison.scss',
})
export class AssessmentHistoryComparison {
  readonly comparison = input<AssessmentComparison | null>(null);
  readonly count = input(0);
  readonly loading = input(false);
  readonly error = input('');
  readonly retry = output<void>();
  readonly period = historyPeriod;
  readonly number = resultNumber;
  readonly change = historyChange;
  negative(value: string | null) { return value !== null && Number(value) < 0; }
  positive(value: string | null) { return value !== null && Number(value) > 0; }
}
