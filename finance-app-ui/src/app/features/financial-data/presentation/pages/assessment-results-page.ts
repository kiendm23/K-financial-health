import { Component, DestroyRef, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AssessmentUseCases } from '../../application/assessment.use-cases';
import { AssessmentRepository } from '../../domain/assessment';
import { dateLabel } from '../../domain/financial-entry';
import { HttpAssessmentRepository } from '../../infrastructure/http/http-assessment.repository';
import { FinanceIcon } from '../components/finance-icon';
import { AssessmentResultSummary } from '../components/assessment-result-summary';
import { AssessmentResultCriteria } from '../components/assessment-result-criteria';
import { AssessmentResultsFacade } from '../state/assessment-results.facade';

@Component({
  selector: 'app-assessment-results-page',
  imports: [DatePipe, RouterLink, FinanceIcon, AssessmentResultSummary, AssessmentResultCriteria],
  providers: [AssessmentUseCases, AssessmentResultsFacade, { provide: AssessmentRepository, useClass: HttpAssessmentRepository }],
  templateUrl: './assessment-results-page.html',
  styleUrl: './assessment-results-page.scss',
})
export class AssessmentResultsPage {
  protected readonly state = inject(AssessmentResultsFacade);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly destroy = inject(DestroyRef);
  protected readonly date = dateLabel;

  constructor() {
    this.route.queryParamMap.pipe(takeUntilDestroyed()).subscribe(params => {
      const requested = params.get('assessmentId');
      void this.state.open(requested).then(id => {
        if (id && requested === null && !this.destroy.destroyed && this.route.snapshot.queryParamMap.get('assessmentId') === null)
          void this.router.navigate([], { relativeTo: this.route, queryParams: { assessmentId: id }, replaceUrl: true });
      });
    });
  }
  protected select(id: string) {
    void this.router.navigate([], { relativeTo: this.route, queryParams: { assessmentId: id } });
  }
  protected selectionOnPage() { return this.state.periods().some(row => row.id === this.state.selectedId()); }
}
