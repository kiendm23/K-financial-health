import { AbstractControl, ValidatorFn } from '@angular/forms';
import { MAX_RULE_VERSION } from '../../domain/models/scoring-rule';
import { pointDecimal, PointDecimalKind } from '../../domain/validation/rule-decimal';
import {
  indicatorCode,
  normalizeRuleWeights,
  ruleRatio,
} from '../../domain/validation/rule-parameters';

export const ruleCodeValidator: ValidatorFn = (control) => {
  const text = String(control.value ?? '').trim();
  return text && [...text].length <= 100 ? null : { code: true };
};
export const componentCodeValidator: ValidatorFn = (control) => {
  try {
    indicatorCode(String(control.value ?? ''));
    return null;
  } catch (error: unknown) {
    return { component: error instanceof Error ? error.message : 'Mã không hợp lệ.' };
  }
};
export const ratioValidator: ValidatorFn = (control) => {
  try {
    ruleRatio(String(control.value ?? ''));
    return null;
  } catch (error: unknown) {
    return { ratio: error instanceof Error ? error.message : 'Tỷ lệ không hợp lệ.' };
  }
};
export const weightRowsValidator: ValidatorFn = (control) => {
  const rows = control.value as { code: string; weight: string }[];
  for (const row of rows) {
    try {
      indicatorCode(row.code);
      ruleRatio(row.weight);
    } catch {
      return null;
    }
  }
  try {
    normalizeRuleWeights(rows);
    return null;
  } catch (error: unknown) {
    return { weights: error instanceof Error ? error.message : 'Tỷ lệ kết hợp không hợp lệ.' };
  }
};
export const ruleVersionValidator: ValidatorFn = (control) =>
  Number.isInteger(control.value) && control.value >= 1 && control.value <= MAX_RULE_VERSION
    ? null
    : { version: true };

export function decimalValidator(kind: PointDecimalKind): ValidatorFn {
  return (control) => {
    try {
      pointDecimal(String(control.value ?? ''), kind);
      return null;
    } catch (error: unknown) {
      return { decimal: error instanceof Error ? error.message : 'Số không hợp lệ.' };
    }
  };
}
export const distinctInputsValidator: ValidatorFn = (control: AbstractControl) => {
  const values = control.value as { inputValue: string }[];
  const seen = new Set<string>();
  for (const point of values) {
    try {
      const normalized = pointDecimal(point.inputValue, 'input');
      if (seen.has(normalized)) return { duplicateInputs: true };
      seen.add(normalized);
    } catch {
      /* Individual controls display invalid/empty values. */
    }
  }
  return null;
};
