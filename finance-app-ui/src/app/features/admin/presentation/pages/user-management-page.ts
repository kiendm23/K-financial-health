import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { ManagedAccount, ManagedAccountPage, UserManagementApi } from '../../infrastructure/http/user-management-api';

@Component({
  selector: 'app-user-management-page',
  imports: [DatePipe],
  providers: [UserManagementApi],
  templateUrl: './user-management-page.html',
  styleUrl: './user-management-page.scss',
})
export class UserManagementPage {
  private readonly api = inject(UserManagementApi);
  private readonly auth = inject(AuthFacade);
  private readonly router = inject(Router);

  protected readonly filter = signal('all');
  protected readonly list = signal<ManagedAccountPage | null>(null);
  protected readonly listLoading = signal(false);
  protected readonly listError = signal('');
  protected readonly panelOpen = signal(false);
  protected readonly account = signal<ManagedAccount | null>(null);
  protected readonly detailLoading = signal(false);
  protected readonly detailError = signal('');
  protected readonly saving = signal(false);
  protected readonly notice = signal('');
  protected readonly busy = computed(() => this.listLoading() || this.detailLoading() || this.saving());

  constructor() {
    void this.load(0);
  }

  protected changeFilter(value: string): void {
    if (this.busy()) return;
    this.filter.set(value);
    this.closeDetails();
    this.list.set(null);
    void this.load(0);
  }

  protected changePage(page: number): void {
    if (!this.busy()) void this.load(page);
  }

  protected async showDetails(userId: string): Promise<void> {
    if (this.busy()) return;
    this.panelOpen.set(true);
    this.account.set(null);
    this.detailError.set('');
    this.notice.set('');
    this.detailLoading.set(true);
    try {
      this.account.set(await this.api.get(userId));
    } catch (error) {
      this.detailError.set(this.message(error, 'Không tải được thông tin tài khoản. Vui lòng thử lại.'));
    } finally {
      this.detailLoading.set(false);
    }
  }

  protected closeDetails(): void {
    if (this.detailLoading() || this.saving()) return;
    this.panelOpen.set(false);
    this.account.set(null);
    this.detailError.set('');
    this.notice.set('');
  }

  protected async changeStatus(): Promise<void> {
    const account = this.account();
    if (!account || this.busy()) return;
    this.saving.set(true);
    this.detailError.set('');
    this.notice.set('');
    try {
      const updated = await this.api.changeStatus(account.userId, !account.active);
      this.account.set(updated);
      this.notice.set(updated.active ? 'Đã kích hoạt tài khoản.' : 'Đã vô hiệu hóa tài khoản.');
      await this.load(this.list()?.page ?? 0);
    } catch (error) {
      this.detailError.set(this.message(error, 'Không cập nhật được trạng thái tài khoản. Vui lòng thử lại.'));
    } finally {
      this.saving.set(false);
    }
  }

  protected statusLabel(active: boolean): string {
    return active ? 'Đang hoạt động' : 'Đã vô hiệu hóa';
  }

  private async load(page: number): Promise<void> {
    this.listLoading.set(true);
    this.listError.set('');
    const active = this.filter() === 'all' ? null : this.filter() === 'active';
    try {
      let result = await this.api.list(page, active);
      if (page > 0 && page >= result.totalPages) {
        result = await this.api.list(Math.max(0, result.totalPages - 1), active);
      }
      this.list.set(result);
    } catch (error) {
      this.list.set(null);
      this.listError.set(this.message(error, 'Không tải được danh sách tài khoản. Vui lòng thử lại.'));
    } finally {
      this.listLoading.set(false);
    }
  }

  private message(error: unknown, fallback: string): string {
    if (!(error instanceof HttpErrorResponse)) return fallback;
    if (error.status === 401) {
      this.auth.invalidateSession();
      void this.router.navigate(['/auth/sign-in']);
      return 'Phiên đăng nhập đã hết hạn.';
    }
    if (error.status === 403) return 'Bạn không có quyền quản lý tài khoản.';
    const message = error.error?.message;
    return typeof message === 'string' && message.trim() ? message : fallback;
  }
}
