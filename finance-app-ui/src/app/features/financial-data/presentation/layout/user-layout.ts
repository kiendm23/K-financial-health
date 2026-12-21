import { Component, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { authErrorMessage } from '../../../auth/presentation/forms/auth-error-message';
import { FinanceIcon, FinanceIconName } from '../components/finance-icon';

@Component({
  selector: 'app-user-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, FinanceIcon],
  templateUrl: './user-layout.html',
  styleUrl: './user-layout.scss',
})
export class UserLayout {
  protected readonly auth = inject(AuthFacade);
  private readonly router = inject(Router);
  protected readonly error = signal<string | null>(null);
  protected readonly initials = computed(() =>
    (this.auth.user()?.fullName.trim().split(/\s+/) ?? [])
      .slice(-2)
      .map((part) => part.charAt(0))
      .join('')
      .toLocaleUpperCase('vi'),
  );
  protected readonly items: readonly { label: string; icon: FinanceIconName; ready: boolean; path?: string }[] = [
    { label: 'Tổng quan', icon: 'home', ready: true, path: '/app/overview' },
    { label: 'Dữ liệu tài chính', icon: 'data', ready: true, path: '/app/financial-data' },
    { label: 'Đánh giá', icon: 'check', ready: true, path: '/app/assessment' },
    { label: 'Kết quả', icon: 'chart', ready: true, path: '/app/results' },
    { label: 'Lịch sử', icon: 'history', ready: true, path: '/app/history' },
  ];
  protected async signOut(): Promise<void> {
    if (this.auth.busy()) return;
    this.error.set(null);
    try {
      await this.auth.signOut();
      await this.router.navigate(['/auth/sign-in']);
    } catch (error: unknown) {
      this.error.set(authErrorMessage(error));
    }
  }
}
