import { afterNextRender, Component, computed, effect, ElementRef, inject, Injector, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Assessment, AssessmentInputs } from '../../domain/assessment';
import { dateLabel } from '../../domain/financial-entry';
import { moneyLabel, moneyMinor } from '../../domain/money';
import { FinanceIcon } from './finance-icon';
import { FinanceMonthPicker } from './finance-month-picker';

export interface ReserveBalanceDraft { amount: string; date: string; }

@Component({
  selector: 'app-reserve-balance-panel',
  imports: [FormsModule, RouterLink, FinanceIcon, FinanceMonthPicker],
  templateUrl: './reserve-balance-panel.html',
  styleUrl: './reserve-balance-panel.scss',
})
export class ReserveBalancePanel {
  readonly row = input<AssessmentInputs | null>(null);
  readonly periods = input<Assessment[]>([]);
  readonly selectedId = input('');
  readonly page = input(0);
  readonly pages = input(0);
  readonly busy = input(false);
  readonly choosePeriod = output<string>();
  readonly pageChange = output<number>();
  readonly reload = output<void>();
  readonly save = output<ReserveBalanceDraft>();
  readonly formOpen = signal(true);
  readonly search = signal('');
  readonly filterMonth = signal('');
  readonly date = dateLabel;
  readonly visibleBalance = computed(() => {
    const row = this.row();
    if (!row || row.reserve.availableReserveAmount === null || !row.reserve.balanceAsOfDate) return null;
    const reserve = row.reserve;
    if (this.filterMonth() && !reserve.balanceAsOfDate!.startsWith(this.filterMonth())) return null;
    const query = this.search().trim().toLocaleLowerCase('vi');
    const text = `${reserve.balanceAsOfDate} ${this.date(reserve.balanceAsOfDate)} ${reserve.availableReserveAmount} ${this.money(reserve.availableReserveAmount)}`;
    return !query || text.toLocaleLowerCase('vi').includes(query) ? reserve : null;
  });
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly injector = inject(Injector);
  private lastPeriodId = '';
  private lastBalanceDate: string | null = null;
  amount = '';
  asOf = '';
  note = '';

  constructor() {
    effect(() => {
      const row = this.row();
      if (!row) return;
      this.amount = row.reserve.availableReserveAmount ?? '';
      this.asOf = row.reserve.balanceAsOfDate ?? '';
      if (row.assessment.id !== this.lastPeriodId) {
        this.note = '';
        this.search.set('');
      }
      if (row.assessment.id !== this.lastPeriodId || row.reserve.balanceAsOfDate !== this.lastBalanceDate)
        this.filterMonth.set(row.reserve.balanceAsOfDate?.slice(0, 7) ?? '');
      this.lastPeriodId = row.assessment.id;
      this.lastBalanceDate = row.reserve.balanceAsOfDate;
    });
  }
  money(value: string | null | undefined): string {
    const minor = value == null ? null : moneyMinor(value);
    return minor === null ? '—' : moneyLabel(minor);
  }
  selectionOnPage() { return this.periods().some(period => period.id === this.selectedId()); }
  openEditor() {
    if (this.busy() || !this.row()?.inputRevision) return;
    this.formOpen.set(true);
    afterNextRender(() => {
      const form = this.host.nativeElement.querySelector<HTMLElement>('.reserve-form');
      form?.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
      form?.querySelector<HTMLInputElement>('input')?.focus({ preventScroll: true });
    }, { injector: this.injector });
  }
  cancel() {
    if (this.busy()) return;
    const reserve = this.row()?.reserve;
    this.amount = reserve?.availableReserveAmount ?? '';
    this.asOf = reserve?.balanceAsOfDate ?? '';
    this.note = '';
    this.formOpen.set(false);
  }
  submit() {
    if (this.busy() || !this.row()?.inputRevision) return;
    this.save.emit({ amount: this.amount, date: this.asOf });
  }
}
