import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { AuthError } from '../../domain/errors/auth-error';
import { AuthLayout } from '../components/auth-layout/auth-layout';
import { AuthSession } from '../components/auth-session/auth-session';
import { authErrorMessage } from '../forms/auth-error-message';
import {
  fullNameValidator,
  matchingPasswords,
  optionalEmailValidator,
  trimmedRequired,
  vietnamesePhoneValidator,
} from '../forms/auth.validators';
import { AuthFacade } from '../state/auth.facade';

@Component({
  selector: 'app-auth-page',
  imports: [ReactiveFormsModule, RouterLink, AuthLayout, AuthSession],
  templateUrl: './auth-page.html',
  styleUrl: './auth-page.scss',
})
export class AuthPage implements OnInit {
  private readonly builder = inject(FormBuilder).nonNullable;
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthFacade);
  protected readonly activeTab = toSignal(
    this.route.data.pipe(map((data) => (data['tab'] === 'register' ? 'register' : 'login'))),
    { initialValue: 'login' },
  );
  protected readonly busy = computed(() => this.auth.busy() || this.auth.restoring());
  protected readonly error = signal<string | null>(null);
  protected readonly showRecoveryHelp = signal(false);
  protected readonly showLoginPassword = signal(false);
  protected readonly showRegisterPassword = signal(false);
  protected readonly showConfirmPassword = signal(false);

  protected readonly loginForm = this.builder.group({
    username: ['', [trimmedRequired]],
    password: ['', [trimmedRequired]],
  });
  protected readonly registerForm = this.builder.group(
    {
      fullName: ['', [trimmedRequired, fullNameValidator]],
      phoneNumber: ['', [trimmedRequired, vietnamesePhoneValidator]],
      email: ['', [optionalEmailValidator]],
      password: ['', [trimmedRequired, Validators.minLength(6), Validators.maxLength(40)]],
      confirmPassword: ['', [trimmedRequired]],
      acceptDataProcessing: [false, [Validators.requiredTrue]],
    },
    { validators: matchingPasswords },
  );

  constructor() {
    this.loginForm.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => this.error.set(null));
    this.registerForm.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => this.error.set(null));
  }

  ngOnInit(): void {
    void this.restoreAndRedirect();
  }

  protected async onLogin(element: HTMLFormElement): Promise<void> {
    if (this.busy() || !this.validate(this.loginForm, element)) {
      return;
    }
    this.error.set(null);
    try {
      await this.auth.signIn(this.loginForm.getRawValue());
      this.clearCredentials();
      await this.redirectAfterAuthentication();
    } catch (error: unknown) {
      this.error.set(authErrorMessage(error));
    }
  }

  protected async onRegister(element: HTMLFormElement): Promise<void> {
    if (this.busy() || !this.validate(this.registerForm, element)) {
      return;
    }
    this.error.set(null);
    const { fullName, phoneNumber, email, password } = this.registerForm.getRawValue();
    try {
      // Confirmation and consent are not fields in the current signup DTO.
      await this.auth.signUp({ fullName, phoneNumber, email, password });
      this.clearCredentials();
      await this.redirectAfterAuthentication();
    } catch (error: unknown) {
      this.error.set(authErrorMessage(error));
      if (error instanceof AuthError) {
        if (error.code === 'EXISTED_EMAIL') {
          this.registerForm.controls.email.setErrors({ alreadyExists: true });
        } else if (error.code === 'EXISTED_PHONE_NUMBER') {
          this.registerForm.controls.phoneNumber.setErrors({ alreadyExists: true });
        }
      }
    }
  }

  protected async onSignOut(): Promise<void> {
    if (this.busy()) {
      return;
    }
    this.error.set(null);
    try {
      await this.auth.signOut();
      this.clearCredentials();
      await this.router.navigate(['/auth/sign-in']);
    } catch (error: unknown) {
      this.error.set(authErrorMessage(error));
    }
  }

  protected fieldError(form: FormGroup, name: string): string | null {
    const field = form.get(name);
    if (!field?.touched) {
      return null;
    }
    if (field.hasError('required')) {
      return name === 'acceptDataProcessing'
        ? 'Bạn cần đồng ý xử lý dữ liệu để tiếp tục.'
        : 'Vui lòng điền thông tin này.';
    }
    if (field.hasError('alreadyExists')) {
      return name === 'email' ? 'Email này đã được sử dụng.' : 'Số điện thoại này đã được sử dụng.';
    }
    if (field.hasError('fullNameLength')) {
      return 'Họ và tên phải có từ 3 đến 50 ký tự.';
    }
    if (field.hasError('phone')) {
      return 'Nhập số di động Việt Nam hợp lệ, ví dụ 0912345678.';
    }
    if (field.hasError('email')) {
      return 'Địa chỉ email không hợp lệ hoặc vượt quá 255 ký tự.';
    }
    if (field.hasError('minlength') || field.hasError('maxlength')) {
      return 'Mật khẩu phải có từ 6 đến 40 ký tự.';
    }
    if (name === 'confirmPassword' && form.hasError('passwordMismatch')) {
      return 'Mật khẩu xác nhận không khớp.';
    }
    return null;
  }

  private validate(form: FormGroup, element: HTMLFormElement): boolean {
    this.error.set(null);
    form.markAllAsTouched();
    if (form.valid) {
      return true;
    }
    (
      element.querySelector<HTMLInputElement>('input.ng-invalid') ??
      element.querySelector<HTMLInputElement>('[name="confirmPassword"]')
    )?.focus();
    return false;
  }

  private async restoreAndRedirect(): Promise<void> {
    await this.auth.restoreSession();
    await this.redirectAfterAuthentication();
  }

  private async redirectAfterAuthentication(): Promise<void> {
    if (['ROLE_ADMIN', 'ROLE_MODERATOR'].includes(this.auth.user()?.role ?? '')) {
      await this.router.navigate(['/admin/criteria'], { replaceUrl: true });
    } else if (this.auth.user()) {
      await this.router.navigate(['/app/financial-data'], { replaceUrl: true });
    }
  }

  private clearCredentials(): void {
    this.loginForm.reset();
    this.registerForm.reset();
    this.showLoginPassword.set(false);
    this.showRegisterPassword.set(false);
    this.showConfirmPassword.set(false);
  }
}
