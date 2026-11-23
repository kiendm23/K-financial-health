import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/** Match Java domain limits measured in Unicode code points, after client normalization. */
export function criterionText(maximum: number): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = typeof control.value === 'string' ? control.value.trim() : '';
    if (!value) {
      return { required: true };
    }
    return [...value].length <= maximum ? null : { codePointMax: true };
  };
}
