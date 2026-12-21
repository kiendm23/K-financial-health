import { Routes } from '@angular/router';
import { UserLayout } from './presentation/layout/user-layout';

export const FINANCIAL_DATA_ROUTES: Routes = [
  {
    path: '',
    component: UserLayout,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'overview' },
      {
        path: 'overview',
        loadComponent: () => import('./presentation/pages/overview-page').then(module => module.OverviewPage),
      },
      {
        path: 'history',
        loadComponent: () => import('./presentation/pages/assessment-history-page').then(
          (module) => module.AssessmentHistoryPage,
        ),
      },
      {
        path: 'results',
        loadComponent: () => import('./presentation/pages/assessment-results-page').then(
          (module) => module.AssessmentResultsPage,
        ),
      },
      {
        path: 'assessment',
        loadComponent: () =>
          import('./presentation/components/assessment-input-panel').then(
            (module) => module.AssessmentInputPanel,
          ),
      },
      {
        path: 'financial-data',
        loadComponent: () =>
          import('./presentation/pages/financial-data-page').then(
            (module) => module.FinancialDataPage,
          ),
      },
    ],
  },
];
