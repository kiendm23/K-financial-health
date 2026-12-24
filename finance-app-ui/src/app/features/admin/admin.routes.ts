import { provideScoringRules } from '../scoring-rules/scoring-rule.providers';
import { provideScoringModels } from '../scoring-models/scoring-model.providers';
import { Routes } from '@angular/router';
import { provideFormulas } from '../scoring-configuration/formula.providers';
import { provideIndicators } from '../scoring-configuration/indicator.providers';
import { provideScoringConfiguration } from '../scoring-configuration/scoring-configuration.providers';
import { userManagementGuard } from '../auth/presentation/guards/admin.guard';

export const ADMIN_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./presentation/layout/admin-layout').then((module) => module.AdminLayout),
    children: [
      {
        path: 'users',
        canActivate: [userManagementGuard],
        title: 'Quản lý tài khoản | Finance App',
        loadComponent: () =>
          import('./presentation/pages/user-management-page').then((module) => module.UserManagementPage),
      },
      {
        path: 'scoring-rules',
        providers: [provideScoringRules()],
        title: 'Quy tắc chấm điểm | Finance App',
        loadComponent: () =>
          import('../scoring-rules/presentation/pages/scoring-rules-page').then(
            (module) => module.ScoringRulesPage,
          ),
      },
      {
        path: 'model-versions',
        providers: [provideScoringModels()],
        children: [
          {
            path: '',
            pathMatch: 'full',
            title: 'Phiên bản mô hình | Finance App',
            loadComponent: () =>
              import('../scoring-models/presentation/pages/model-versions-page').then(
                (module) => module.ModelVersionsPage,
              ),
          },
          {
            path: ':versionId',
            title: 'Cấu hình phiên bản | Finance App',
            loadComponent: () =>
              import('../scoring-models/presentation/pages/draft-model-page').then(
                (module) => module.DraftModelPage,
              ),
          },
        ],
      },
      {
        path: 'formulas',
        providers: [provideFormulas()],
        title: 'Công thức | Finance App',
        loadComponent: () =>
          import('../scoring-configuration/presentation/pages/formulas-page').then(
            (module) => module.FormulasPage,
          ),
      },
      {
        path: 'indicators',
        title: 'Quản lý đặc trưng | Finance App',
        providers: [provideScoringConfiguration(), provideIndicators()],
        loadComponent: () =>
          import('../scoring-configuration/presentation/pages/indicators-page').then(
            (module) => module.IndicatorsPage,
          ),
      },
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
