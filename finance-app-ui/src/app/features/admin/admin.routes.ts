import { Routes } from '@angular/router';
import { provideScoringConfiguration } from '../scoring-configuration/scoring-configuration.providers';

export const ADMIN_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./presentation/layout/admin-layout').then((module) => module.AdminLayout),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'criteria' },
      {
        path: 'criteria',
        title: 'Tiêu chí đánh giá | Finance App',
        providers: [provideScoringConfiguration()],
        loadComponent: () =>
          import('../scoring-configuration/presentation/pages/criteria-page').then(
            (module) => module.CriteriaPage,
          ),
      },
    ],
  },
];
