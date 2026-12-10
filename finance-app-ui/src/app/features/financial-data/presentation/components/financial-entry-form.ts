import { Component, computed, effect, inject, input, output, untracked } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import {
  FinancialEntry,
  FinancialEntryInput,
  FinancialKind,
  isCalendarDate,
  PaymentStatus,
  todayDate,
} from '../../domain/financial-entry';
import { moneyMinor } from '../../domain/money';
import { FinanceIcon } from './finance-icon';

@Component({
  selector: 'app-financial-entry-form',
  imports: [ReactiveFormsModule, FinanceIcon],
  templateUrl: './financial-entry-form.html',
  styleUrl: './financial-entry-form.scss',
})
export class FinancialEntryForm {
  readonly kind = input<FinancialKind>('expense');
  readonly entry = input<FinancialEntry | null>(null);
  readonly title = input('Thêm khoản chi');
  readonly busy = input(false);
  readonly allowTypeChange = input(false);
  readonly interactive = input(true);
  readonly submitted = output<FinancialEntryInput>();
  readonly cancelled = output<void>();
  private readonly fb = inject(FormBuilder).nonNullable;
  protected readonly today = todayDate();
  protected readonly form = this.fb.group({
    transactionKind: this.fb.control<FinancialKind>('expense'),
    date: ['', [Validators.required]],
    amount: ['', [Validators.required]],
    description: [''],
    category: ['essential'],
    paymentStatus: this.fb.control<PaymentStatus>('UNKNOWN'),
    fullyPaidAt: [''],
  });
  private readonly selectedKind = toSignal(this.form.controls.transactionKind.valueChanges, {
    initialValue: 'expense' as FinancialKind,
  });
  protected readonly currentKind = computed(() =>
    this.allowTypeChange() ? this.selectedKind() : this.kind(),
  );
  protected readonly payment = toSignal(this.form.controls.paymentStatus.valueChanges, {
    initialValue: 'UNKNOWN' as PaymentStatus,
  });
  constructor() {
    effect(() => {
      const kind = this.kind(),
        entry = this.entry();
      untracked(() => {
        this.form.reset({
          transactionKind: kind,
          date: entry?.date ?? '',
          amount: entry?.amount ?? '',
          description: entry?.description ?? '',
          category:
            entry?.kind === 'expense'
              ? entry.isEssential === null
                ? 'unknown'
                : entry.isEssential
                  ? 'essential'
                  : 'optional'
              : entry
                ? 'unknown'
                : 'essential',
          paymentStatus: entry?.kind === 'bills' ? entry.paymentStatus : 'UNKNOWN',
          fullyPaidAt: entry?.kind === 'bills' ? (entry.fullyPaidAt ?? '') : '',
        });
        this.form.controls.date.setValidators([
          Validators.required,
          (control) =>
            !isCalendarDate(control.value) || (kind === 'fund' && control.value > this.today)
              ? { date: true }
              : null,
        ]);
        this.form.controls.amount.setValidators([
          Validators.required,
          (control) => {
            const value = moneyMinor(String(control.value));
            return value === null || (kind !== 'fund' && value === 0n) ? { amount: true } : null;
          },
        ]);
        this.form.controls.description.setValidators(
          kind === 'bills'
            ? [
                (control) => (!String(control.value).trim() ? { required: true } : null),
                (control) =>
                  Array.from(String(control.value).trim()).length > 255
                    ? { maxlength: true }
                    : null,
              ]
            : [
                (control) =>
                  Array.from(String(control.value)).length > 500 ? { maxlength: true } : null,
              ],
        );
        this.form.controls.fullyPaidAt.setValidators([
          (control) =>
            control.value && (!isCalendarDate(control.value) || control.value > this.today)
              ? { date: true }
              : null,
        ]);
        this.form.updateValueAndValidity();
        Object.values(this.form.controls).forEach((control) => control.updateValueAndValidity());
      });
    });
    effect(() => {
      if (this.payment() !== 'FULLY_PAID')
        untracked(() => this.form.controls.fullyPaidAt.reset(''));
    });
  }
  protected error(name: keyof typeof this.form.controls): string | null {
    const control = this.form.controls[name];
    if (!control.touched || control.valid) return null;
    if (control.hasError('required')) return 'Vui lòng điền thông tin này.';
    if (name === 'amount')
      return this.kind() === 'fund'
        ? 'Nhập số dư từ 0, tối đa 17 chữ số và 2 số thập phân.'
        : 'Nhập số tiền lớn hơn 0, tối đa 17 chữ số và 2 số thập phân.';
    if (control.hasError('maxlength'))
      return this.kind() === 'bills' ? 'Tối đa 255 ký tự.' : 'Tối đa 500 ký tự.';
    return this.kind() === 'fund' || name === 'fullyPaidAt'
      ? 'Nhập ngày hợp lệ, không ở tương lai.'
      : 'Nhập ngày hợp lệ từ 01/01/1000 đến 31/12/9999.';
  }
  protected submit(element: HTMLFormElement): void {
    if (this.busy() || !this.interactive()) return;
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      element.querySelector<HTMLElement>('.ng-invalid:not(form)')?.focus();
      return;
    }
    const raw = this.form.getRawValue(),
      kind = this.currentKind();
    const common = { date: raw.date, amount: raw.amount, description: raw.description };
    const input: FinancialEntryInput =
      kind === 'expense'
        ? {
            ...common,
            kind,
            isEssential: raw.category === 'unknown' ? null : raw.category === 'essential',
          }
        : kind === 'bills'
          ? {
              ...common,
              kind,
              paymentStatus: raw.paymentStatus,
              fullyPaidAt: raw.paymentStatus === 'FULLY_PAID' ? raw.fullyPaidAt || null : null,
            }
          : { ...common, kind };
    this.submitted.emit(input);
  }
}
