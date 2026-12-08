import { Routes } from '@angular/router';
import { UserLayout } from './presentation/layout/user-layout';

export const FINANCIAL_DATA_ROUTES: Routes = [
  {
    path: '',
    component: UserLayout,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'financial-data' },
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
