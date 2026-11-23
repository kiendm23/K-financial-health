import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { authErrorMessage } from '../../../auth/presentation/forms/auth-error-message';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';

@Component({
  selector: 'app-admin-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './admin-layout.html',
  styleUrl: './admin-layout.scss',
})
export class AdminLayout {
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthFacade);
  protected readonly error = signal<string | null>(null);

  protected async signOut(): Promise<void> {
    if (this.auth.busy()) {
      return;
    }
    this.error.set(null);
    try {
      await this.auth.signOut();
      await this.router.navigate(['/auth/sign-in']);
    } catch (error: unknown) {
      this.error.set(authErrorMessage(error));
    }
  }
}
