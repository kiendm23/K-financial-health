import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { AssessmentUseCases } from '../../application/assessment.use-cases';
import { BillUseCases } from '../../application/bill.use-cases';
import { OverviewUseCases } from '../../application/overview.use-cases';
import { AssessmentRepository } from '../../domain/assessment';
import { BillRepository } from '../../domain/bill.repository';
import { FinancialTransactionRepository } from '../../domain/financial-transaction.repository';
import { HttpAssessmentRepository } from '../../infrastructure/http/http-assessment.repository';
import { HttpBillRepository } from '../../infrastructure/http/http-bill.repository';
import { HttpFinancialTransactionRepository } from '../../infrastructure/http/http-financial-transaction.repository';
import { OverviewFacade } from '../state/overview.facade';
import { FinanceIcon } from '../components/finance-icon';
import { OverviewScoreCard } from '../components/overview-score-card';
import { OverviewReadinessCard } from '../components/overview-readiness-card';
import { OverviewMonthlyChart } from '../components/overview-monthly-chart';
import { OverviewUpcomingCard } from '../components/overview-upcoming-card';

@Component({
  selector: 'app-overview-page',
  imports: [RouterLink, FinanceIcon, OverviewScoreCard, OverviewReadinessCard, OverviewMonthlyChart, OverviewUpcomingCard],
  providers: [
    { provide: AssessmentRepository, useClass: HttpAssessmentRepository },
    { provide: BillRepository, useClass: HttpBillRepository },
    { provide: FinancialTransactionRepository, useClass: HttpFinancialTransactionRepository },
    AssessmentUseCases,
    { provide: OverviewUseCases, useFactory: () => new OverviewUseCases(inject(AssessmentRepository), inject(FinancialTransactionRepository), inject(BillRepository)) },
    { provide: BillUseCases, useFactory: () => new BillUseCases(inject(BillRepository)) },
    OverviewFacade,
  ],
  templateUrl: './overview-page.html',
  styleUrl: './overview-page.scss',
})
export class OverviewPage {
  protected readonly state = inject(OverviewFacade);
  protected readonly auth = inject(AuthFacade);
  constructor() { void this.state.load(); }
}
