/** VND amounts use DECIMAL(19,2); never convert stored money to floating point. */
export function moneyMinor(value: string): bigint | null {
  const normalized = value.trim().replace(',', '.');
  if (!/^\d+(?:\.\d+)?$/.test(normalized)) return null;
  const [rawWhole, rawFraction = ''] = normalized.split('.');
  const whole = rawWhole.replace(/^0+(?=\d)/, '');
  const fraction = rawFraction.replace(/0+$/, '');
  if (whole.length > 17 || fraction.length > 2) return null;
  return BigInt(whole) * 100n + BigInt(fraction.padEnd(2, '0'));
}
export function moneyDecimal(value: bigint): string {
  const sign = value < 0n ? '-' : '';
  const positive = value < 0n ? -value : value;
  return `${sign}${positive / 100n}.${String(positive % 100n).padStart(2, '0')}`;
}
export function moneyLabel(value: bigint): string {
  const negative = value < 0n;
  const positive = negative ? -value : value;
  const fraction = positive % 100n;
  return `${negative ? '−' : ''}${(positive / 100n).toLocaleString('vi-VN')}${fraction ? ',' + String(fraction).padStart(2, '0') : ''} ₫`;
}
export function sumMoney(values: readonly { readonly amount: string }[]): bigint {
  return values.reduce((sum, row) => sum + (moneyMinor(row.amount) ?? 0n), 0n);
}
