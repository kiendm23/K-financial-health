import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export function indicatorText(maximum: number): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = typeof control.value === 'string' ? control.value.trim() : '';
    if (!value) return { required: true };
    return [...value].length <= maximum ? null : { codePointMax: true };
  };
}
