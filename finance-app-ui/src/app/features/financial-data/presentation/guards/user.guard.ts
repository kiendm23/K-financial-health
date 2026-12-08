import { inject } from '@angular/core';
import { CanMatchFn, Router } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';

export const userGuard: CanMatchFn = async () => {
  const auth = inject(AuthFacade),
    router = inject(Router);
  await auth.restoreSession();
  return auth.user() ? true : router.createUrlTree(['/auth/sign-in']);
};
