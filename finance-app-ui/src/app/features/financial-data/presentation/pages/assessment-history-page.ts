import { Component, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AssessmentUseCases } from '../../application/assessment.use-cases';
import { AssessmentRepository } from '../../domain/assessment';
import { HttpAssessmentRepository } from '../../infrastructure/http/http-assessment.repository';
import { AssessmentHistoryFacade } from '../state/assessment-history.facade';
import { AssessmentHistoryChart } from '../components/assessment-history-chart';
import { AssessmentHistoryComparison } from '../components/assessment-history-comparison';
import { FinanceIcon } from '../components/finance-icon';
import { historyPeriod } from '../components/assessment-history-format';
import { resultNumber } from '../components/assessment-result-format';
import { AssessmentGradeBadge } from '../components/assessment-grade-badge';

@Component({
  selector: 'app-assessment-history-page',
  imports: [DatePipe, RouterLink, AssessmentHistoryChart, AssessmentHistoryComparison, FinanceIcon, AssessmentGradeBadge],
  providers: [AssessmentUseCases, AssessmentHistoryFacade, { provide: AssessmentRepository, useClass: HttpAssessmentRepository }],
  templateUrl: './assessment-history-page.html',
  styleUrl: './assessment-history-page.scss',
})
export class AssessmentHistoryPage {
  protected readonly state = inject(AssessmentHistoryFacade);
  protected readonly period = historyPeriod;
  protected readonly number = resultNumber;
  constructor() { void this.state.loadPage(0); }
}
