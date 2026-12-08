import { ScoringRuleError } from '../errors/scoring-rule-error';
import { RuleParameters, ScoringRuleType } from '../models/scoring-rule';
import { compareDecimal, pointDecimal } from './rule-decimal';

function invalid(message: string): never {
  throw new ScoringRuleError('VALIDATION_ERROR', message);
}
export function indicatorCode(raw: string): string {
  const code = raw.trim().toUpperCase();
  if (!code || [...raw.trim()].length > 50 || [...code].length > 50)
    return invalid('Mã đặc trưng bắt buộc, tối đa 50 ký tự sau chuẩn hóa.');
  return code;
}
export function ruleRatio(raw: string): string {
  const value = pointDecimal(raw, 'input');
  if (compareDecimal(value, '0') <= 0 || compareDecimal(value, '1') > 0)
    return invalid(
      'Tỷ lệ kết hợp phải lớn hơn 0, không vượt quá 1 và tối đa 10 chữ số thập phân có nghĩa.',
    );
  return value;
}
export function ratioTotal(values: readonly string[]): string {
  const total = values.reduce((sum, raw) => {
    const [integer, fraction = ''] = ruleRatio(raw).split('.');
    return sum + BigInt(integer + fraction.padEnd(10, '0'));
  }, 0n);
  const digits = total.toString().padStart(11, '0');
  return pointDecimal(digits.slice(0, -10) + '.' + digits.slice(-10), 'input');
}
export function normalizeRuleWeights(
  rows: readonly { code: string; weight: string }[],
): Readonly<Record<string, string>> {
  if (rows.length < 2) return invalid('Quy tắc kết hợp cần ít nhất hai mã đặc trưng.');
  const entries = rows.map((row) => [indicatorCode(row.code), ruleRatio(row.weight)] as const);
  if (new Set(entries.map(([code]) => code)).size !== entries.length)
    return invalid('Mã đặc trưng không được trùng sau chuẩn hóa.');
  if (ratioTotal(entries.map(([, value]) => value)) !== '1')
    return invalid('Tổng tỷ lệ kết hợp điểm phải bằng 1.');
  return Object.fromEntries(entries);
}
export function normalizeRuleParameters(type: ScoringRuleType, value: unknown): RuleParameters {
  const object =
    typeof value === 'object' && value !== null && !Array.isArray(value)
      ? (value as Record<string, unknown>)
      : null;
  const keys = object ? Object.keys(object) : [];
  if (type === 'LINEAR_INTERPOLATION') {
    if (value !== null && (!object || keys.length !== 0))
      return invalid('Quy tắc nội suy không nhận tham số riêng.');
    return null;
  }
  if (type === 'SINGLE_INDICATOR') {
    if (
      !object ||
      keys.length !== 1 ||
      keys[0] !== 'indicatorCode' ||
      typeof object['indicatorCode'] !== 'string'
    )
      return invalid('Quy tắc lấy điểm cần một mã đặc trưng.');
    return { indicatorCode: indicatorCode(object['indicatorCode']) };
  }
  if (
    !object ||
    keys.length !== 1 ||
    keys[0] !== 'weights' ||
    typeof object['weights'] !== 'object' ||
    object['weights'] === null ||
    Array.isArray(object['weights'])
  )
    return invalid('Quy tắc kết hợp cần bảng mã đặc trưng và tỷ lệ.');
  const rows = Object.entries(object['weights'] as Record<string, unknown>).map(
    ([code, weight]) => {
      if (typeof weight !== 'string')
        return invalid('Tỷ lệ trong model frontend phải được giữ dạng thập phân chính xác.');
      return { code, weight };
    },
  );
  return { weights: normalizeRuleWeights(rows) };
}
