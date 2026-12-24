import { inject } from '@angular/core';
import { CanActivateFn, CanMatchFn, Router } from '@angular/router';
import { AuthFacade } from '../state/auth.facade';

export const adminGuard: CanMatchFn = async () => {
  const auth = inject(AuthFacade);
  const router = inject(Router);
  await auth.restoreSession();
  return ['ROLE_ADMIN', 'ROLE_MODERATOR'].includes(auth.user()?.role ?? '') ? true : router.createUrlTree(['/auth/sign-in']);
};

export const userManagementGuard: CanActivateFn = async () => {
  const auth = inject(AuthFacade);
  const router = inject(Router);
  await auth.restoreSession();
  const user = auth.user();
  if (!user) return router.createUrlTree(['/auth/sign-in']);
  return user.role === 'ROLE_ADMIN' ? true : router.createUrlTree(['/admin/criteria']);
};
