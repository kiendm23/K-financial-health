import { AssessmentHistoryEntry } from '../../domain/assessment-history';
import { resultNumber } from './assessment-result-format';

export function historyPeriod(row: AssessmentHistoryEntry): string {
  const [sy, sm] = row.periodStart.split('-'), [ey, em] = row.periodEnd.split('-');
  return sy === ey ? `${sm} – ${em}/${ey}` : `${sm}/${sy} – ${em}/${ey}`;
}
export function historyOrder(a: AssessmentHistoryEntry, b: AssessmentHistoryEntry): number {
  return a.periodEnd.localeCompare(b.periodEnd) || a.periodStart.localeCompare(b.periodStart) ||
    (a.completedAt ?? '').localeCompare(b.completedAt ?? '') || (BigInt(a.id) < BigInt(b.id) ? -1 : a.id === b.id ? 0 : 1);
}
export function historyChange(value: string | null): string {
  if (value === null) return '—';
  const formatted = resultNumber(value);
  return Number(value) > 0 ? '+' + formatted : formatted;
}
