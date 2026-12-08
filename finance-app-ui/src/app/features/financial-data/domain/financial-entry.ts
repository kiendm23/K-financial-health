export type FinancialKind = 'income' | 'expense' | 'fund' | 'bills';
export type PaymentStatus = 'UNKNOWN' | 'NOT_FULLY_PAID' | 'FULLY_PAID';

interface EntryFields {
  readonly date: string;
  readonly amount: string;
  readonly description: string;
}
export type FinancialEntryInput = EntryFields &
  (
    | { readonly kind: 'income' | 'fund' }
    | { readonly kind: 'expense'; readonly isEssential: boolean | null }
    | {
        readonly kind: 'bills';
        readonly paymentStatus: PaymentStatus;
        readonly fullyPaidAt: string | null;
      }
  );
export type FinancialEntry = FinancialEntryInput & { readonly id: number };

export function todayDate(): string {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
}
export function isCalendarDate(value: string): boolean {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(value)) return false;
  const [year, month, day] = value.split('-').map(Number);
  if (year < 1900 || year > 9999 || month < 1 || month > 12 || day < 1) return false;
  return day <= new Date(year, month, 0).getDate();
}
export function dateLabel(value: string | null): string {
  return value ? value.split('-').reverse().join('/') : '—';
}
export function monthLabel(value: string): string {
  const [year, month] = value.split('-');
  return `Tháng ${Number(month)}/${year}`;
}
