import { inject, makeEnvironmentProviders } from '@angular/core';
import { RestoreSessionUseCase } from './application/use-cases/restore-session.use-case';
import { SignInUseCase } from './application/use-cases/sign-in.use-case';
import { SignOutUseCase } from './application/use-cases/sign-out.use-case';
import { SignUpUseCase } from './application/use-cases/sign-up.use-case';
import { AuthRepository } from './domain/repositories/auth.repository';
import { HttpAuthRepository } from './infrastructure/repositories/http-auth.repository';

/** Composition root: framework-free use cases depend on the repository port. */
export function provideAuth() {
  return makeEnvironmentProviders([
    { provide: AuthRepository, useClass: HttpAuthRepository },
    { provide: SignInUseCase, useFactory: () => new SignInUseCase(inject(AuthRepository)) },
    { provide: SignUpUseCase, useFactory: () => new SignUpUseCase(inject(AuthRepository)) },
    {
      provide: RestoreSessionUseCase,
      useFactory: () => new RestoreSessionUseCase(inject(AuthRepository)),
    },
    { provide: SignOutUseCase, useFactory: () => new SignOutUseCase(inject(AuthRepository)) },
  ]);
}
