import { inject, Injectable, signal } from '@angular/core';
import { RestoreSessionUseCase } from '../../application/use-cases/restore-session.use-case';
import { SignInUseCase } from '../../application/use-cases/sign-in.use-case';
import { SignOutUseCase } from '../../application/use-cases/sign-out.use-case';
import { SignUpUseCase } from '../../application/use-cases/sign-up.use-case';
import { AuthError } from '../../domain/errors/auth-error';
import { AuthUser, SignInCredentials, SignUpDetails } from '../../domain/models/auth-user';

@Injectable({ providedIn: 'root' })
export class AuthFacade {
  private readonly signInUseCase = inject(SignInUseCase);
  private readonly signUpUseCase = inject(SignUpUseCase);
  private readonly signOutUseCase = inject(SignOutUseCase);
  private readonly restoreUseCase = inject(RestoreSessionUseCase);
  private readonly currentUser = signal<AuthUser | null>(null);
  private readonly changingSession = signal(false);
  private readonly restoringSession = signal(true);
  private restoration: Promise<void> | null = null;

  readonly user = this.currentUser.asReadonly();
  readonly busy = this.changingSession.asReadonly();
  readonly restoring = this.restoringSession.asReadonly();

  restoreSession(): Promise<void> {
    this.restoration ??= this.restoreUseCase
      .execute()
      .then((user) => this.currentUser.set(user))
      .catch(() => {
        // The login form remains available if no session exists or the server is offline.
        this.currentUser.set(null);
      })
      .finally(() => this.restoringSession.set(false));
    return this.restoration;
  }

  signIn(credentials: SignInCredentials): Promise<void> {
    return this.changeSession(async () => {
      this.currentUser.set(await this.signInUseCase.execute(credentials));
    });
  }

  signUp(details: SignUpDetails): Promise<void> {
    return this.changeSession(async () => {
      this.currentUser.set(await this.signUpUseCase.execute(details));
    });
  }

  invalidateSession(): void {
    this.currentUser.set(null);
  }

  signOut(): Promise<void> {
    return this.changeSession(async () => {
      await this.signOutUseCase.execute();
      // Keep the session visible if the backend cannot confirm logout.
      this.currentUser.set(null);
    });
  }

  private async changeSession(action: () => Promise<void>): Promise<void> {
    if (this.changingSession() || this.restoringSession()) {
      throw new AuthError('BUSY', 'Vui lòng chờ yêu cầu hiện tại hoàn tất.');
    }
    this.changingSession.set(true);
    try {
      await action();
    } finally {
      this.changingSession.set(false);
    }
  }
}
