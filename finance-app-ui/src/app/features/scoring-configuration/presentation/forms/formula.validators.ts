import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';
import { FormulaError } from '../../domain/errors/formula-error';
import { FORMULA_IMPLEMENTATION_KEYS, JsonObject } from '../../domain/models/formula';
import { validateFormulaSchema } from '../../domain/validation/formula-schema';

export function formulaText(maximum?: number): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = typeof control.value === 'string' ? control.value.trim() : '';
    if (!value) return { required: true };
    return maximum !== undefined && [...value].length > maximum ? { codePointMax: true } : null;
  };
}
export const formulaVersion: ValidatorFn = (control) =>
  typeof control.value === 'number' && Number.isInteger(control.value) ? null : { integer: true };

export const formulaImplementation: ValidatorFn = (control) =>
  (FORMULA_IMPLEMENTATION_KEYS as readonly unknown[]).includes(control.value)
    ? null
    : { implementation: true };

export function parseFormulaSchema(text: string): JsonObject {
  let value: unknown;
  try {
    value = JSON.parse(text);
  } catch {
    throw new FormulaError(
      'INVALID_SCHEMA',
      'JSON chưa đúng cú pháp. Kiểm tra dấu ngoặc, dấu phẩy và dấu nháy.',
    );
  }
  return validateFormulaSchema(value);
}
export const formulaSchema: ValidatorFn = (control) => {
  if (typeof control.value !== 'string' || !control.value.trim()) return { required: true };
  try {
    parseFormulaSchema(control.value);
    return null;
  } catch (error: unknown) {
    return {
      schema: error instanceof FormulaError ? error.message : 'Cấu trúc đầu vào không hợp lệ.',
    };
  }
};
export const formulaCodeFilter: ValidatorFn = (control) =>
  typeof control.value === 'string' && [...control.value.trim()].length > 100
    ? { codePointMax: true }
    : null;
