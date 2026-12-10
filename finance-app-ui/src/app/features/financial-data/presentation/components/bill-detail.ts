import { Component, input, output } from '@angular/core';
import { Bill } from '../../domain/bill';
import { dateLabel } from '../../domain/financial-entry';
import { moneyLabel, moneyMinor } from '../../domain/money';
import { FinanceIcon } from './finance-icon';

@Component({
  selector: 'app-bill-detail',
  imports: [FinanceIcon],
  templateUrl: './bill-detail.html',
  styleUrl: './bill-detail.scss',
})
export class BillDetail {
  readonly bill = input<Bill | null>(null);
  readonly loading = input(false);
  readonly error = input<string | null>(null);
  readonly close = output<void>();
  readonly retry = output<void>();
  protected readonly date = dateLabel;
  protected amount(value: string): string {
    return moneyLabel(moneyMinor(value)!);
  }
  protected time(value: string): string {
    const [day, time] = value.split('T');
    return `${dateLabel(day)} ${time ?? ''}`;
  }
}
