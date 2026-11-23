import { Routes } from '@angular/router';

export const AUTH_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'sign-in' },
  {
    path: 'sign-in',
    title: 'Đăng nhập | Finance App',
    data: { tab: 'login' },
    loadComponent: () => import('./presentation/pages/auth-page').then((page) => page.AuthPage),
  },
  {
    path: 'sign-up',
    title: 'Đăng ký | Finance App',
    data: { tab: 'register' },
    loadComponent: () => import('./presentation/pages/auth-page').then((page) => page.AuthPage),
  },
];
