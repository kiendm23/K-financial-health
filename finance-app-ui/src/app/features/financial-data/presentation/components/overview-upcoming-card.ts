import { Component, effect, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Bill } from '../../domain/bill';
import { dateLabel } from '../../domain/financial-entry';
import { moneyLabel, moneyMinor } from '../../domain/money';
import { overviewAddDays, overviewDayDifference } from '../../domain/overview';

@Component({
  selector: 'app-overview-upcoming-card',
  imports: [FormsModule, RouterLink],
  templateUrl: './overview-upcoming-card.html',
  styleUrl: './overview-upcoming-card.scss',
})
export class OverviewUpcomingCard {
  readonly rows = input<Bill[]>([]);
  readonly today = input.required<string>();
  readonly loading = input(false);
  readonly busy = input(false);
  readonly error = input('');
  readonly notice = input('');
  readonly paymentError = input('');
  readonly paidBill = input<Bill | null>(null);
  readonly begin = output<string>();
  readonly cancel = output<void>();
  readonly confirm = output<string>();
  readonly date = dateLabel;
  paidDate = '';
  constructor() { effect(() => { this.paidBill(); this.paidDate = ''; }); }
  through() { return overviewAddDays(this.today(), 30); }
  due(row: Bill) {
    const days = overviewDayDifference(row.dueDate, this.today());
    return days === 0 ? 'Đến hạn hôm nay' : `Còn ${days} ngày`;
  }
  money(value: string) { const amount = moneyMinor(value); return amount === null ? '—' : moneyLabel(amount); }
}
