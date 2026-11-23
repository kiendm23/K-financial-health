import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';
import { AuthUser, SignInCredentials, SignUpDetails } from '../../domain/models/auth-user';
import { AuthRepository } from '../../domain/repositories/auth.repository';
import { AuthHttpResponse, CurrentUserHttpResponse } from '../http/auth-http.dto';
import { toAuthError } from '../http/auth-http-error';
import { SessionRefreshService } from '../http/session-refresh.service';

@Injectable()
export class HttpAuthRepository extends AuthRepository {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);
  private readonly refresh = inject(SessionRefreshService);

  override signIn(credentials: SignInCredentials): Promise<AuthUser> {
    return this.createSession('/auth/signin', credentials);
  }

  override signUp(details: SignUpDetails): Promise<AuthUser> {
    return this.createSession('/auth/signup', details);
  }

  override async getCurrentUser(): Promise<AuthUser> {
    try {
      const response = await firstValueFrom(
        this.http.get<CurrentUserHttpResponse>(this.baseUrl + '/users/me', { timeout: 10_000 }),
      );
      return {
        id: response.userId,
        username: response.email || response.phoneNumber,
        fullName: response.fullName,
        role: response.role,
        avatarUrl: response.avatarUrl,
      };
    } catch (error: unknown) {
      throw toAuthError(error);
    }
  }

  override async signOut(): Promise<void> {
    // If an RT is currently rotating, revoke the new token instead of the old one.
    await this.refresh.waitForPendingRefresh();
    try {
      await firstValueFrom(
        this.http.post<void>(this.baseUrl + '/auth/signout', null, { timeout: 10_000 }),
      );
      this.refresh.sessionChanged();
    } catch (error: unknown) {
      throw toAuthError(error);
    }
  }

  private async createSession(
    path: string,
    body: SignInCredentials | SignUpDetails,
  ): Promise<AuthUser> {
    try {
      const response = await firstValueFrom(
        this.http.post<AuthHttpResponse>(this.baseUrl + path, body, { timeout: 10_000 }),
      );
      this.refresh.sessionChanged();
      // Explicit projection keeps AT/RT out of component state and browser storage.
      return {
        id: response.userId,
        username: response.username,
        fullName: response.fullName,
        role: response.role,
        avatarUrl: response.avatarUrl,
      };
    } catch (error: unknown) {
      throw toAuthError(error);
    }
  }
}
