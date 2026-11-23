import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, from, switchMap, throwError } from 'rxjs';
import { API_BASE_URL, isApiRequest } from '../../../../core/config/api.config';
import { SessionRefreshService } from './session-refresh.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const baseUrl = inject(API_BASE_URL);
  if (!isApiRequest(request.url, baseUrl)) {
    return next(request);
  }

  const refresh = inject(SessionRefreshService);
  const generation = refresh.generation;
  const cookieRequest = request.clone({
    withCredentials: true,
    headers: request.headers.delete('Authorization'),
  });

  // Authentication failures must not recursively refresh or retry credentials.
  if (request.url.startsWith(baseUrl + '/auth/')) {
    return next(cookieRequest);
  }

  return next(cookieRequest).pipe(
    catchError((error: unknown) => {
      if (!(error instanceof HttpErrorResponse) || error.status !== 401) {
        return throwError(() => error);
      }
      // A late 401 can belong to the session that another request already refreshed.
      const refreshed = generation === refresh.generation ? refresh.refresh() : Promise.resolve();
      // A failure of this replay propagates directly; there is no second replay.
      return from(refreshed).pipe(switchMap(() => next(cookieRequest)));
    }),
  );
};
