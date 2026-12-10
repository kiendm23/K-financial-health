import { Component, input, output } from '@angular/core';
import { FinancialEntry, FinancialKind, dateLabel, todayDate } from '../../domain/financial-entry';
import { moneyLabel, moneyMinor } from '../../domain/money';
import { FinanceIcon } from './finance-icon';

@Component({
  selector: 'app-financial-entry-table',
  imports: [FinanceIcon],
  templateUrl: './financial-entry-table.html',
  styleUrl: './financial-entry-table.scss',
})
export class FinancialEntryTable {
  readonly kind = input<FinancialKind>('expense');
  readonly rows = input<readonly FinancialEntry[]>([]);
  readonly busy = input(false);
  readonly loading = input(false);
  readonly searching = input(false);
  readonly persisted = input(false);
  readonly canEdit = input(true);
  readonly canRemove = input(true);
  readonly error = input<string | null>(null);
  readonly details = output<FinancialEntry>();
  readonly edit = output<FinancialEntry>();
  readonly remove = output<FinancialEntry>();
  protected readonly date = dateLabel;
  protected openRow(row: FinancialEntry, event: MouseEvent): void {
    if (this.persisted() && !this.busy() && !(event.target as HTMLElement).closest('button'))
      this.details.emit(row);
  }
  protected rowKey(row: FinancialEntry, event: KeyboardEvent): void {
    if (event.target !== event.currentTarget || !this.persisted() || this.busy()) return;
    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault();
      this.details.emit(row);
    }
  }
  protected amount(value: string): string {
    return moneyLabel(moneyMinor(value) ?? 0n);
  }
  protected badge(row: FinancialEntry): string {
    if (row.kind === 'expense')
      return row.isEssential === true
        ? 'Thiết yếu'
        : row.isEssential === false
          ? 'Không thiết yếu'
          : 'Chưa phân loại';
    if (row.kind !== 'bills') return '';
    if (row.paymentStatus === 'UNKNOWN') return 'Chưa rõ';
    if (row.paymentStatus === 'NOT_FULLY_PAID')
      return row.date < todayDate() ? 'Quá hạn · Chưa trả đủ' : 'Chưa trả đủ';
    return row.fullyPaidAt
      ? row.fullyPaidAt <= row.date
        ? 'Đúng hạn'
        : 'Trễ hạn'
      : 'Đã trả đủ · Chưa rõ ngày';
  }
  protected tone(row: FinancialEntry): string {
    if (row.kind === 'expense') return row.isEssential === true ? 'teal' : 'neutral';
    if (row.kind !== 'bills') return 'neutral';
    if (row.paymentStatus === 'FULLY_PAID' && row.fullyPaidAt)
      return row.fullyPaidAt <= row.date ? 'teal' : 'late';
    return row.paymentStatus === 'NOT_FULLY_PAID' && row.date < todayDate() ? 'late' : 'neutral';
  }
}
