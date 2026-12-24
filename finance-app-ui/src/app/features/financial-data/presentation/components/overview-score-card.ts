import { Component, computed, input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { OverviewScores } from '../../domain/overview';
import { scoreDifference } from '../../domain/assessment-history';
import { historyChange, historyPeriod } from './assessment-history-format';
import { resultNumber } from './assessment-result-format';
import { AssessmentGradeBadge } from './assessment-grade-badge';

@Component({
  selector: 'app-overview-score-card',
  imports: [DatePipe, RouterLink, AssessmentGradeBadge],
  templateUrl: './overview-score-card.html',
  styleUrl: './overview-score-card.scss',
})
export class OverviewScoreCard {
  readonly scores = input.required<OverviewScores>();
  readonly loading = input(false);
  readonly error = input('');
  readonly number = resultNumber;
  readonly period = historyPeriod;
  readonly change = historyChange;
  readonly delta = computed(() => {
    const { current, previous } = this.scores();
    return current?.totalScore != null && previous?.totalScore != null ? scoreDifference(current.totalScore, previous.totalScore) : null;
  });
  readonly progress = computed(() => Number(this.scores().current?.totalScore ?? 0));
}
