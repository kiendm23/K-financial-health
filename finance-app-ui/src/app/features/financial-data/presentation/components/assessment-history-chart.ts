import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AssessmentHistoryEntry } from '../../domain/assessment-history';
import { historyOrder, historyPeriod } from './assessment-history-format';
import { resultNumber } from './assessment-result-format';

@Component({
  selector: 'app-assessment-history-chart',
  imports: [RouterLink],
  templateUrl: './assessment-history-chart.html',
  styleUrl: './assessment-history-chart.scss',
})
export class AssessmentHistoryChart {
  readonly rows = input<AssessmentHistoryEntry[]>([]);
  readonly points = computed(() => this.rows().filter(row => row.totalScore !== null).sort(historyOrder));
  readonly period = historyPeriod;
  readonly number = resultNumber;
  height(score: string | null) { return score === null ? 0 : Number(score) * 2; }
}
