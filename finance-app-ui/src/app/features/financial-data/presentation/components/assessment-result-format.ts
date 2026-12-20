/** Display the server's decimal values without recomputing or rounding the score. */
export function resultNumber(value: string): string {
  const match = /^(-?)(\d+)(?:\.(\d+))?$/.exec(value);
  if (!match) return '—';
  const whole = BigInt(match[2]).toLocaleString('vi-VN');
  const fraction = (match[3] ?? '').replace(/0+$/, '');
  const negative = match[1] && (BigInt(match[2]) !== 0n || fraction) ? '−' : '';
  return negative + whole + (fraction ? ',' + fraction : '');
}
export function resultWeight(value: string): string {
  const [whole, fraction = ''] = value.split('.');
  const shifted = whole + fraction.padEnd(2, '0');
  const position = whole.length + 2;
  return resultNumber(shifted.slice(0, position) + (shifted.length > position ? '.' + shifted.slice(position) : '')) + '%';
}
export function resultIndicator(value: string, unit: string): string {
  const suffix = unit === 'PERCENT' || unit === '%' ? '%' : unit === 'MONTH' ? ' tháng' : unit ? ' ' + unit : '';
  return resultNumber(value) + suffix;
}
