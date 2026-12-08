import {
  afterNextRender,
  Component,
  computed,
  ElementRef,
  inject,
  Injector,
  signal,
} from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FinancialEntry, FinancialEntryInput, FinancialKind } from '../../domain/financial-entry';
import { FINANCIAL_DATA_PROVIDERS } from '../../financial-data.providers';
import { FinanceIcon } from '../components/finance-icon';
import { FinancialEntryForm } from '../components/financial-entry-form';
import { FinancialEntryTable } from '../components/financial-entry-table';
import { FinancialDataFacade } from '../state/financial-data.facade';

const TABS: readonly { kind: FinancialKind; label: string; add: string; hint: string }[] = [
  {
    kind: 'income',
    label: 'Thu nhập',
    add: 'Thêm khoản thu',
    hint: 'Ghi mọi khoản tiền bạn nhận được. Chuyển tiền giữa các tài khoản của chính bạn không tính là thu nhập.',
  },
  {
    kind: 'expense',
    label: 'Chi tiêu',
    add: 'Thêm khoản chi',
    hint: 'Chọn khoản chi là thiết yếu (ăn uống, tiền nhà, điện nước…) hay không thiết yếu. Chuyển khoản nội bộ không tính là chi.',
  },
  {
    kind: 'fund',
    label: 'Quỹ dự phòng',
    add: 'Cập nhật số dư',
    hint: 'Ghi số tiền dự phòng có thể sử dụng tại ngày xác nhận. Mỗi lần cập nhật là một số dư, không phải một khoản thu mới.',
  },
  {
    kind: 'bills',
    label: 'Khoản phải thanh toán',
    add: 'Thêm khoản',
    hint: 'Ghi số tiền phải trả, ngày đến hạn và tình trạng trả đủ. Ngày trả đủ là ngày hoàn tất toàn bộ khoản thanh toán.',
  },
];
@Component({
  selector: 'app-financial-data-page',
  imports: [FinanceIcon, FinancialEntryForm, FinancialEntryTable],
  providers: FINANCIAL_DATA_PROVIDERS,
  templateUrl: './financial-data-page.html',
  styleUrl: './financial-data-page.scss',
})
export class FinancialDataPage {
  protected readonly data = inject(FinancialDataFacade);
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly injector = inject(Injector);
  protected readonly tabs = TABS;
  protected readonly activeTab = computed(() => TABS.find((tab) => tab.kind === this.data.kind())!);
  protected readonly formOpen = signal(true);
  protected readonly editing = signal<FinancialEntry | null>(null);
  protected readonly deleting = signal<FinancialEntry | null>(null);
  protected readonly formTitle = computed(() =>
    this.editing()
      ? this.data.kind() === 'income'
        ? 'Sửa khoản thu'
        : this.data.kind() === 'expense'
          ? 'Sửa khoản chi'
          : this.data.kind() === 'fund'
            ? 'Sửa số dư quỹ dự phòng'
            : 'Sửa khoản phải thanh toán'
      : this.data.kind() === 'fund'
        ? 'Cập nhật số dư quỹ dự phòng'
        : this.data.kind() === 'bills'
          ? 'Thêm khoản phải thanh toán'
          : this.activeTab().add,
  );
  constructor() {
    const tab = inject(ActivatedRoute).snapshot.queryParamMap.get('tab');
    if (TABS.some((item) => item.kind === tab)) this.data.kind.set(tab as FinancialKind);
    void this.data.load();
  }
  protected selectTab(kind: FinancialKind): void {
    if (this.data.saving() || this.data.kind() === kind) return;
    this.data.kind.set(kind);
    this.data.search.set('');
    this.data.error.set(null);
    this.data.notice.set(null);
    this.editing.set(null);
    this.deleting.set(null);
    this.formOpen.set(true);
  }
  protected changeMonth(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (/^(?:19|[2-9]\d)\d{2}-(?:0[1-9]|1[0-2])$/.test(input.value))
      this.data.month.set(input.value);
    else input.value = this.data.month();
    this.deleting.set(null);
  }
  protected add(): void {
    this.editing.set(null);
    this.deleting.set(null);
    this.data.error.set(null);
    this.data.notice.set(null);
    this.formOpen.set(false);
    // Recreate a blank form even if a previous unsaved new form was already open.
    afterNextRender(
      () => {
        this.formOpen.set(true);
        this.focus('app-financial-entry-form input');
      },
      { injector: this.injector },
    );
  }
  protected edit(row: FinancialEntry): void {
    this.editing.set(row);
    this.deleting.set(null);
    this.data.error.set(null);
    this.data.notice.set(null);
    this.formOpen.set(true);
    this.focus('app-financial-entry-form input');
  }
  protected requestDelete(row: FinancialEntry): void {
    this.deleting.set(row);
    this.focus('#delete-financial-entry');
  }
  protected async save(input: FinancialEntryInput): Promise<void> {
    if (await this.data.save(input, this.editing()?.id)) {
      this.editing.set(null);
      this.formOpen.set(false);
    }
  }
  protected async confirmDelete(): Promise<void> {
    const row = this.deleting();
    if (row && (await this.data.remove(row.id))) {
      if (this.editing()?.id === row.id) {
        this.editing.set(null);
        this.formOpen.set(false);
      }
      this.deleting.set(null);
    }
  }
  private focus(selector: string): void {
    afterNextRender(
      () => {
        const element = this.host.nativeElement.querySelector<HTMLElement>(selector);
        element?.scrollIntoView({ block: 'nearest' });
        element?.focus({ preventScroll: true });
      },
      { injector: this.injector },
    );
  }
}
