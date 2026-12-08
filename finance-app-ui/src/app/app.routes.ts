import { Routes } from '@angular/router';
import { adminGuard } from './features/auth/presentation/guards/admin.guard';
import { userGuard } from './features/financial-data/presentation/guards/user.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'auth/sign-in' },
  {
    path: 'auth',
    loadChildren: () => import('./features/auth/auth.routes').then((module) => module.AUTH_ROUTES),
  },
  {
    path: 'admin',
    canMatch: [adminGuard],
    loadChildren: () =>
      import('./features/admin/admin.routes').then((module) => module.ADMIN_ROUTES),
  },
  {
    path: 'app',
    canMatch: [userGuard],
    loadChildren: () =>
      import('./features/financial-data/financial-data.routes').then(
        (module) => module.FINANCIAL_DATA_ROUTES,
      ),
  },
  { path: '**', redirectTo: 'auth/sign-in' },
];
