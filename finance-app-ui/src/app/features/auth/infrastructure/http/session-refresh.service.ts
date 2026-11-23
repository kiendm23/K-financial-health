import { HttpBackend, HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';

@Injectable({ providedIn: 'root' })
export class SessionRefreshService {
  private readonly http = new HttpClient(inject(HttpBackend));
  private readonly baseUrl = inject(API_BASE_URL);
  private inFlight: Promise<void> | null = null;
  private rejection: HttpErrorResponse | null = null;
  private revision = 0;

  get generation(): number {
    return this.revision;
  }

  /** Call after a new login, registration or successful logout. */
  sessionChanged(): void {
    this.revision++;
    this.rejection = null;
  }

  refresh(): Promise<void> {
    if (this.rejection) {
      return Promise.reject(this.rejection);
    }
    if (!this.inFlight) {
      // HttpBackend bypasses the interceptor chain, preventing refresh loops.
      this.inFlight = firstValueFrom(
        this.http.post<unknown>(this.baseUrl + '/auth/refreshtoken', null, {
          withCredentials: true,
          timeout: 10_000,
        }),
      )
        .then(() => {
          this.revision++;
        })
        .catch((error: unknown) => {
          // An expired RT cannot become valid again without a new session.
          if (error instanceof HttpErrorResponse && [401, 403].includes(error.status)) {
            this.rejection = error;
          }
          throw error;
        })
        .finally(() => {
          this.inFlight = null;
        });
    }
    return this.inFlight;
  }

  async waitForPendingRefresh(): Promise<void> {
    await this.inFlight?.catch(() => undefined);
  }
}
