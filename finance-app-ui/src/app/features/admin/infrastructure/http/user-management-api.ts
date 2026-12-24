import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';

export interface ManagedAccount {
  userId: string;
  fullName: string;
  email: string | null;
  phoneNumber: string | null;
  active: boolean;
  createdAt: string | null;
  updatedAt: string | null;
}

export interface ManagedAccountPage {
  content: ManagedAccount[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

@Injectable()
export class UserManagementApi {
  private readonly http = inject(HttpClient);
  private readonly url = inject(API_BASE_URL) + '/users';

  list(page: number, active: boolean | null): Promise<ManagedAccountPage> {
    let params = new HttpParams().set('page', page);
    if (active !== null) params = params.set('active', active);
    return firstValueFrom(this.http.get<ManagedAccountPage>(this.url, { params, timeout: 10000 }));
  }

  get(userId: string): Promise<ManagedAccount> {
    return firstValueFrom(
      this.http.get<ManagedAccount>(this.url + '/' + encodeURIComponent(userId), { timeout: 10000 }),
    );
  }

  changeStatus(userId: string, active: boolean): Promise<ManagedAccount> {
    const path = this.url + '/' + encodeURIComponent(userId) + '/status';
    return firstValueFrom(this.http.patch<ManagedAccount>(path, { active }, { timeout: 10000 }));
  }
}
