import { InjectionToken } from '@angular/core';

export const API_BASE_URL = new InjectionToken<string>('API_BASE_URL', {
  providedIn: 'root',
  factory: () => '/api',
});

export function isApiRequest(url: string, baseUrl: string): boolean {
  return url === baseUrl || url.startsWith(baseUrl + '/') || url.startsWith(baseUrl + '?');
}
