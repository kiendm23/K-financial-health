import { Component, input, output } from '@angular/core';
import { AuthUser } from '../../../domain/models/auth-user';

@Component({
  selector: 'app-auth-session',
  templateUrl: './auth-session.html',
  styleUrl: './auth-session.scss',
})
export class AuthSession {
  readonly user = input.required<AuthUser>();
  readonly busy = input(false);
  readonly error = input<string | null>(null);
  readonly signOut = output<void>();
}
