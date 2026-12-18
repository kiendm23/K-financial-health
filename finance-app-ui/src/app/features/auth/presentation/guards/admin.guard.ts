import { inject } from '@angular/core';
import { CanMatchFn, Router } from '@angular/router';
import { AuthFacade } from '../state/auth.facade';

export const adminGuard: CanMatchFn = async () => {
  const auth = inject(AuthFacade);
  const router = inject(Router);
  await auth.restoreSession();
  return ['ROLE_ADMIN', 'ROLE_MODERATOR'].includes(auth.user()?.role ?? '') ? true : router.createUrlTree(['/auth/sign-in']);
};
