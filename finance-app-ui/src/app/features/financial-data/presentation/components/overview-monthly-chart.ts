import { afterNextRender, Component, computed, effect, ElementRef, inject, Injector, input, output } from '@angular/core';
import { OverviewMonth } from '../../domain/overview';
import { dateLabel, monthLabel } from '../../domain/financial-entry';
import { moneyLabel } from '../../domain/money';
import { overviewRecentMonths } from '../../domain/overview';

@Component({
  selector: 'app-overview-monthly-chart',
  templateUrl: './overview-monthly-chart.html',
  styleUrl: './overview-monthly-chart.scss',
})
export class OverviewMonthlyChart {
  readonly rows = input<OverviewMonth[]>([]);
  readonly today = input.required<string>();
  readonly window = input(3);
  readonly windowChange = output<number>();
  readonly loading = input(false);
  readonly error = input('');
  readonly date = dateLabel;
  readonly month = monthLabel;
  readonly money = moneyLabel;
  readonly hasData = computed(() => this.rows().some(row => row.income > 0n || row.expense > 0n));
  readonly fromDate = computed(() => overviewRecentMonths(this.today(), this.window())[0] + '-01');
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly injector = inject(Injector);
  readonly maximum = computed(() => this.rows().reduce((max, row) => row.income > max ?
    (row.income > row.expense ? row.income : row.expense) : row.expense > max ? row.expense : max, 1n));
  constructor() {
    effect(() => {
      const index = this.rows().reduce((last, row, index) => row.income > 0n || row.expense > 0n ? index : last, -1);
      if (index < 0) return;
      afterNextRender(() => {
        const scroller = this.host.nativeElement.querySelector<HTMLElement>('.chart-scroll');
        const column = this.host.nativeElement.querySelectorAll<HTMLElement>('.column')[index];
        if (scroller && column) scroller.scrollLeft += column.getBoundingClientRect().left -
          scroller.getBoundingClientRect().left - (scroller.clientWidth - column.clientWidth) / 2;
      }, { injector: this.injector });
    });
  }
  height(value: bigint) { return Number(value * 18000n / this.maximum()) / 100; }
  difference(row: OverviewMonth) { return row.income - row.expense; }
  net(row: OverviewMonth) {
    if (row.income === 0n && row.expense === 0n) return 'Chưa có thu–chi';
    const value = this.difference(row);
    return value < 0n ? 'Chi vượt thu ' + moneyLabel(-value) : value > 0n ? 'Dư ' + moneyLabel(value) : 'Thu bằng chi';
  }
  changeWindow(value: string) { this.windowChange.emit(Number(value)); }
}
