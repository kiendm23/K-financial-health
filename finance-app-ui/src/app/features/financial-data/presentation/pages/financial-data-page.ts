import {
  afterNextRender,
  Component,
  computed,
  effect,
  ElementRef,
  inject,
  Injector,
  signal,
  viewChild,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Router } from '@angular/router';
import { AuthFacade } from '../../../auth/presentation/state/auth.facade';
import { FinancialTransactionDetail } from '../components/financial-transaction-detail';
import { FinancialListPagination } from '../components/financial-list-pagination';
import { BillDetail } from '../components/bill-detail';
import { AssessmentInputPanel } from '../components/assessment-input-panel';
import { BillStatusFilter } from '../components/bill-status-filter';
import { PaymentStatus } from '../../domain/financial-entry';
import { FinancialEntry, FinancialEntryInput, FinancialKind } from '../../domain/financial-entry';
import { FINANCIAL_DATA_PROVIDERS } from '../../financial-data.providers';
import { FinanceIcon } from '../components/finance-icon';
import { FinanceMonthPicker } from '../components/finance-month-picker';
import { FinancialEntryForm } from '../components/financial-entry-form';
import { FinancialEntryTable } from '../components/financial-entry-table';
import { FinancialDataFacade } from '../state/financial-data.facade';

const TABS: readonly { kind: FinancialKind; label: string; add: string; hint: string }[] = [
  {
    kind: 'income',
    label: 'Thu nhập',
    add: 'Thêm khoản thu',
    hint: 'Ghi mọi khoản tiền bạn nhận được.',
  },
  {
    kind: 'expense',
    label: 'Chi tiêu',
    add: 'Thêm khoản chi',
    hint: 'Chọn khoản chi là thiết yếu (ăn uống, tiền nhà, điện nước…) hay không thiết yếu.',
  },
  {
    kind: 'bills',
    label: 'Khoản phải thanh toán',
    add: 'Thêm khoản',
    hint: 'Ghi số tiền phải trả, ngày đến hạn và tình trạng trả đủ. Ngày trả đủ là ngày hoàn tất toàn bộ khoản thanh toán.',
  },
  {
    kind: 'fund',
    label: 'Quỹ dự phòng',
    add: 'Cập nhật số dư',
    hint: 'Ghi số tiền dự phòng có thể sử dụng tại ngày xác nhận. Mỗi lần cập nhật là một số dư, không phải một khoản thu mới.',
  },
];
@Component({
  selector: 'app-financial-data-page',
  imports: [
    FormsModule,
    FinanceIcon,
    FinanceMonthPicker,
    FinancialEntryForm,
    FinancialEntryTable,
    FinancialTransactionDetail,
    FinancialListPagination,
    BillDetail,
    AssessmentInputPanel,
    BillStatusFilter,
  ],
  providers: FINANCIAL_DATA_PROVIDERS,
  templateUrl: './financial-data-page.html',
  styleUrl: './financial-data-page.scss',
})
export class FinancialDataPage {
  protected readonly reservePanel = viewChild(AssessmentInputPanel);
  protected readonly data = inject(FinancialDataFacade);
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly injector = inject(Injector);
  private readonly auth = inject(AuthFacade);
  private readonly router = inject(Router);
  protected readonly tabs = TABS;
  protected readonly activeTab = computed(() => TABS.find((tab) => tab.kind === this.data.kind())!);
  protected readonly formOpen = signal(true);
  protected readonly editing = signal<FinancialEntry | null>(null);
  protected readonly deleting = signal<FinancialEntry | null>(null);
  protected readonly formTitle = computed(() =>
    typeof this.editing()?.id === 'string'
      ? this.data.kind() === 'bills'
        ? 'Sửa khoản phải thanh toán'
        : 'Sửa giao dịch'
      : this.editing()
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
    effect(() => {
      if (this.data.sessionExpired()) {
        this.auth.invalidateSession();
        void this.router.navigate(['/auth/sign-in']);
      }
    });
  }
  protected selectTab(kind: FinancialKind): void {
    if (this.data.saving() || this.data.kind() === kind) return;
    this.data.kind.set(kind);
    void this.router.navigate([], { queryParams: { tab: kind }, queryParamsHandling: 'merge', replaceUrl: true });
    this.data.closeEditor();
    this.data.pageIndex.set(0);
    this.data.closeDetail();
    if (this.data.serverActive() && this.data.needsLoad()) void this.data.load();
    this.data.search.set('');
    this.data.error.set(null);
    this.data.notice.set(null);
    this.editing.set(null);
    this.deleting.set(null);
    this.formOpen.set(true);
  }
  protected changeMonth(month: string): void {
    if (this.data.saving() || month === this.data.month()) return;

    this.data.month.set(month);
    this.cancelEditor();
    this.data.pageIndex.set(0);
    this.data.closeDetail();
    this.deleting.set(null);
    void this.data.load();
  }
  protected add(): void {
    if (this.data.saving() || !this.data.serverActive()) return;
    this.data.closeEditor();
    this.data.closeDetail();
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
    if (this.data.saving()) return;
    if (typeof row.id === 'string') {
      void this.editTransaction(row.id);
      return;
    }
    this.editing.set(row);
    this.deleting.set(null);
    this.data.error.set(null);
    this.data.notice.set(null);
    this.formOpen.set(true);
    this.focus('app-financial-entry-form input');
  }
  protected requestDelete(row: FinancialEntry): void {
    if (this.data.saving() || this.data.kind() === 'bills' || this.data.kind() === 'fund') return;
    this.data.error.set(null);
    this.data.notice.set(null);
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
  protected openDetail(row: FinancialEntry): void {
    if (typeof row.id === 'string') {
      void this.data.openDetail(row.id);
      this.focus(
        this.data.kind() === 'bills'
          ? 'app-bill-detail section'
          : 'app-financial-transaction-detail section',
      );
    }
  }
  protected reload(): void {
    if (this.data.saving()) return;
    this.cancelEditor();
    this.deleting.set(null);
    this.data.closeDetail();
    void this.data.load();
  }
  protected cancelEditor(): void {
    this.data.closeEditor();
    this.editing.set(null);
    this.formOpen.set(false);
  }
  protected retryEdit(): void {
    const id = this.data.editorId();
    if (id) void this.editTransaction(id);
  }
  private async editTransaction(id: string): Promise<void> {
    this.editing.set(null);
    this.formOpen.set(false);
    this.deleting.set(null);
    this.data.closeDetail();
    this.data.error.set(null);
    this.data.notice.set(null);
    const entry = await this.data.loadEditor(id);
    if (entry && this.data.editorId() === id) {
      this.editing.set(entry);
      this.formOpen.set(true);
      this.focus('app-financial-entry-form input');
    }
  }
  protected changeBillStatus(value: PaymentStatus | ''): void {
    if (this.data.saving()) return;
    this.data.billStatus.set(value);
    this.data.setSearch('');
    this.data.closeDetail();
    this.cancelEditor();
    this.deleting.set(null);
    void this.data.load();
  }
}
