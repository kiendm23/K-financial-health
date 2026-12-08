import { ScoringRuleError } from '../errors/scoring-rule-error';

export type PointDecimalKind = 'input' | 'score';

/** Canonical decimal text; no Number(), rounding, truncation or percent conversion. */
export function pointDecimal(raw: string, kind: PointDecimalKind): string {
  const name = kind === 'input' ? 'Giá trị đặc trưng' : 'Điểm quy đổi';
  const text = raw.trim().replace(',', '.');
  const match = /^([+-]?)(?:(\d+)(?:\.(\d*))?|\.(\d+))(?:[eE]([+-]?\d+))?$/.exec(text);
  if (!match) throw new ScoringRuleError('VALIDATION_ERROR', name + ' phải là một số hợp lệ.');
  const whole = match[2] ?? '';
  const fraction = match[3] ?? match[4] ?? '';
  const exponent = Number(match[5] ?? '0');
  if (!Number.isSafeInteger(exponent))
    throw new ScoringRuleError('VALIDATION_ERROR', name + ' vượt giới hạn cho phép.');
  let digits = (whole + fraction).replace(/^0+/, '');
  if (!digits) return '0';
  const significant = digits.replace(/0+$/, '');
  const scale = fraction.length - exponent - (digits.length - significant.length);
  digits = significant;
  const maxInteger = kind === 'input' ? 20 : 3;
  const maxFraction = kind === 'input' ? 10 : 4;
  if (scale > maxFraction || digits.length - scale > maxInteger)
    throw new ScoringRuleError(
      'VALIDATION_ERROR',
      name +
        ' tối đa ' +
        maxInteger +
        ' chữ số phần nguyên và ' +
        maxFraction +
        ' chữ số thập phân có nghĩa; không làm tròn tự động.',
    );
  const unsigned =
    scale <= 0
      ? digits + '0'.repeat(-scale)
      : digits.length <= scale
        ? '0.' + '0'.repeat(scale - digits.length) + digits
        : digits.slice(0, digits.length - scale) + '.' + digits.slice(digits.length - scale);
  const result = (match[1] === '-' ? '-' : '') + unsigned;
  if (kind === 'score' && (compareDecimal(result, '0') < 0 || compareDecimal(result, '100') > 0))
    throw new ScoringRuleError('VALIDATION_ERROR', 'Điểm quy đổi phải nằm trong khoảng 0–100.');
  return result;
}

/** Both arguments are canonical values returned by pointDecimal (scale <= 10). */
export function compareDecimal(a: string, b: string): number {
  const scaled = (value: string) => {
    const [integer, fraction = ''] = value.split('.');
    return BigInt(integer + fraction.padEnd(10, '0'));
  };
  const left = scaled(a),
    right = scaled(b);
  return left < right ? -1 : left > right ? 1 : 0;
}
