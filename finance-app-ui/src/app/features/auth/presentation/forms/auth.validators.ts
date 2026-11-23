import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export const trimmedRequired: ValidatorFn = (control: AbstractControl): ValidationErrors | null =>
  typeof control.value === 'string' && control.value.trim().length > 0 ? null : { required: true };

export const fullNameValidator: ValidatorFn = (
  control: AbstractControl,
): ValidationErrors | null => {
  const length = typeof control.value === 'string' ? control.value.trim().length : 0;
  return length >= 3 && length <= 50 ? null : { fullNameLength: true };
};

export const optionalEmailValidator: ValidatorFn = (
  control: AbstractControl,
): ValidationErrors | null => {
  const value = typeof control.value === 'string' ? control.value.trim() : '';
  return !value || (value.length <= 255 && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value))
    ? null
    : { email: true };
};

export const vietnamesePhoneValidator: ValidatorFn = (
  control: AbstractControl,
): ValidationErrors | null =>
  typeof control.value === 'string' && /^(?:0|\+?84)[35789]\d{8}$/.test(control.value.trim())
    ? null
    : { phone: true };

export const matchingPasswords: ValidatorFn = (group: AbstractControl): ValidationErrors | null =>
  group.get('password')?.value === group.get('confirmPassword')?.value
    ? null
    : { passwordMismatch: true };
