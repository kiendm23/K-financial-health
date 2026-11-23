import { inject } from '@angular/core';
import { CanMatchFn, Router } from '@angular/router';
import { AuthFacade } from '../state/auth.facade';

export const adminGuard: CanMatchFn = async () => {
  const auth = inject(AuthFacade);
  const router = inject(Router);
  await auth.restoreSession();
  return auth.user()?.role === 'ROLE_ADMIN' ? true : router.createUrlTree(['/auth/sign-in']);
};
