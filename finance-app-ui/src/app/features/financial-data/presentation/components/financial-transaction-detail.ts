import { Component, input, output } from '@angular/core';
import { FinancialTransaction } from '../../domain/financial-transaction';
import { dateLabel } from '../../domain/financial-entry';
import { moneyLabel, moneyMinor } from '../../domain/money';
import { FinanceIcon } from './finance-icon';

@Component({
  selector: 'app-financial-transaction-detail',
  imports: [FinanceIcon],
  templateUrl: './financial-transaction-detail.html',
  styleUrl: './financial-transaction-detail.scss',
})
export class FinancialTransactionDetail {
  readonly transaction = input<FinancialTransaction | null>(null);
  readonly loading = input(false);
  readonly error = input<string | null>(null);
  readonly close = output<void>();
  readonly retry = output<void>();
  protected readonly date = dateLabel;
  protected amount(value: string): string {
    return moneyLabel(moneyMinor(value)!);
  }
  protected type(row: FinancialTransaction): string {
    return row.transactionType === 'INCOME'
      ? 'Thu nhập'
      : row.transactionType === 'EXPENSE'
        ? 'Chi tiêu'
        : 'Chuyển khoản nội bộ';
  }
  protected time(value: string): string {
    const [day, time] = value.split('T');
    return `${dateLabel(day)} ${time ?? ''}`;
  }
}
