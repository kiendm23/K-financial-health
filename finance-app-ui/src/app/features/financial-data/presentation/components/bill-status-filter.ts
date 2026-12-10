import { Component, input, output } from '@angular/core';
import { PaymentStatus } from '../../domain/financial-entry';
import { FinanceIcon } from './finance-icon';

@Component({
  selector: 'app-bill-status-filter',
  imports: [FinanceIcon],
  template: `<label for="bill-status-filter">Trạng thái</label>
    <div class="select-wrap">
      <select
        id="bill-status-filter"
        [value]="value()"
        [disabled]="busy()"
        (change)="changed.emit($any($event.target).value)"
      >
        <option value="">Tất cả trạng thái</option>
        <option value="UNKNOWN">Chưa rõ</option>
        <option value="NOT_FULLY_PAID">Chưa trả đủ</option>
        <option value="FULLY_PAID">Đã trả đủ</option></select
      ><app-finance-icon name="chevron" />
    </div>`,
  styleUrls: ['../styles/_finance-controls.scss'],
  styles:
    ':host { display:flex;align-items:center;gap:8px; } label { color:#5b6676;font-size:13px; } select { width:190px; }',
})
export class BillStatusFilter {
  readonly value = input<PaymentStatus | ''>('');
  readonly busy = input(false);
  readonly changed = output<PaymentStatus | ''>();
}
