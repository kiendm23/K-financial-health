import { computed, inject, Injectable, OnDestroy, signal } from '@angular/core';
import { BillUseCases } from '../../application/bill.use-cases';
import { Bill, BillError, billEntry } from '../../domain/bill';
import { FinancialTransactionUseCases } from '../../application/financial-transaction.use-cases';
import {
  FinancialTransaction,
  FinancialTransactionError,
} from '../../domain/financial-transaction';
import {
  FinancialEntry,
  FinancialEntryInput,
  FinancialKind,
  dateLabel,
  todayDate,
  isTransactionKind,
  PaymentStatus,
} from '../../domain/financial-entry';
import { moneyLabel, moneyMinor, sumMoney } from '../../domain/money';

@Injectable()
export class FinancialDataFacade implements OnDestroy {
  private readonly bills = inject(BillUseCases);
  private readonly transactions = inject(FinancialTransactionUseCases);
  private readonly entries = signal<readonly FinancialEntry[]>([]);
  private readonly savedEntries = signal<readonly FinancialTransaction[]>([]);
  private readonly savedBills = signal<readonly Bill[]>([]);
  private readonly editingBill = signal<Bill | null>(null);
  readonly billDetail = signal<Bill | null>(null);
  readonly billStatus = signal<PaymentStatus | ''>('');
  private readonly loadedResource = signal<string | null>(null);
  private readonly resourceKey = computed(() =>
    this.kind() === 'bills' ? 'bills:' + this.billStatus() : 'transactions',
  );
  readonly needsLoad = computed(
    () => this.loadedMonth() !== this.month() || this.loadedResource() !== this.resourceKey(),
  );
  private readonly loadBusy = signal(false);
  private readonly loadFailure = signal<FinancialTransactionError | null>(null);
  private readonly detailFailure = signal<FinancialTransactionError | null>(null);
  private readonly actionFailure = signal<FinancialTransactionError | null>(null);
  private readonly editingTransaction = signal<FinancialTransaction | null>(null);
  private readonly editorFailure = signal<FinancialTransactionError | null>(null);
  private editorRevision = 0;
  readonly editorId = signal<string | null>(null);
  readonly editorLoading = signal(false);
  readonly editorError = computed(() => this.editorFailure()?.message ?? null);
  private loadRevision = 0;
  private detailRevision = 0;
  private requestedMonth: string | null = null;
  private requestedResource: string | null = null;
  readonly loadedMonth = signal<string | null>(null);
  readonly loadProgress = signal({ loaded: 0, total: 0 });
  readonly detail = signal<FinancialTransaction | null>(null);
  readonly detailLoading = signal(false);
  readonly detailId = signal<string | null>(null);
  readonly detailError = computed(() => this.detailFailure()?.message ?? null);
  readonly loadError = computed(() =>
    this.serverActive() ? (this.loadFailure()?.message ?? null) : null,
  );
  readonly sessionExpired = computed(() =>
    [this.loadFailure(), this.detailFailure(), this.actionFailure(), this.editorFailure()].some(
      (error) => error?.code === 'SESSION_EXPIRED',
    ),
  );
  private destroyed = false;
  readonly serverActive = computed(() => this.kind() !== 'fund');
  readonly loading = computed(() => this.serverActive() && this.loadBusy());
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly notice = signal<string | null>(null);
  readonly kind = signal<FinancialKind>('expense');
  readonly month = signal(todayDate().slice(0, 7));
  readonly search = signal('');
  readonly pageIndex = signal(0);
  readonly pageSize = 20;
  private readonly allEntries = computed<readonly FinancialEntry[]>(() => [
    ...this.entries(),
    ...this.savedBills().map(billEntry),
    ...this.savedEntries().map((row) => {
      const common = {
        id: row.id,
        date: row.transactionDate,
        amount: row.amount,
        description: row.description ?? '',
      };
      return row.transactionType === 'EXPENSE'
        ? { ...common, kind: 'expense' as const, isEssential: row.isEssential }
        : {
            ...common,
            kind: row.transactionType === 'INCOME' ? ('income' as const) : ('transfer' as const),
          };
    }),
  ]);
  readonly periodRows = computed(() =>
    this.allEntries()
      .filter((row) => row.kind === this.kind() && row.date.startsWith(this.month()))
      .sort((a, b) => b.date.localeCompare(a.date) || (BigInt(a.id) > BigInt(b.id) ? -1 : 1)),
  );
  readonly rows = computed(() => {
    const query = this.search().trim().toLocaleLowerCase('vi');
    return this.periodRows().filter((row) =>
      `${row.description} ${dateLabel(row.date)} ${row.amount} ${this.category(row)}`
        .toLocaleLowerCase('vi')
        .includes(query),
    );
  });
  readonly pageCount = computed(() => Math.ceil(this.rows().length / this.pageSize));
  readonly currentPage = computed(() =>
    Math.min(this.pageIndex(), Math.max(0, this.pageCount() - 1)),
  );
  readonly visibleRows = computed(() =>
    this.rows().slice(this.currentPage() * this.pageSize, (this.currentPage() + 1) * this.pageSize),
  );
  readonly stats = computed(() =>
    this.baseStats().map((stat) => ({
      ...stat,
      value:
        this.serverActive() &&
        (this.loading() || this.loadError() || this.loadedMonth() !== this.month())
          ? '—'
          : stat.value,
    })),
  );
  private readonly baseStats = computed(() => {
    const rows = this.periodRows(),
      month = Number(this.month().slice(5));
    switch (this.kind()) {
      case 'expense':
        return [
          { label: `Tổng chi tháng ${month}`, value: moneyLabel(sumMoney(rows)) },
          {
            label: 'Chi thiết yếu',
            value: moneyLabel(
              sumMoney(rows.filter((row) => row.kind === 'expense' && row.isEssential === true)),
            ),
          },
          {
            label: 'Chi không thiết yếu',
            value: moneyLabel(
              sumMoney(rows.filter((row) => row.kind === 'expense' && row.isEssential === false)),
            ),
          },
        ];
      case 'income':
        return [
          { label: `Tổng thu tháng ${month}`, value: moneyLabel(sumMoney(rows)) },
          { label: 'Số khoản thu trong tháng', value: `${rows.length} khoản` },
          { label: 'Lần ghi nhận gần nhất', value: dateLabel(rows[0]?.date ?? null) },
        ];
      case 'transfer':
        return [
          { label: `Chuyển nội bộ tháng ${month}`, value: moneyLabel(sumMoney(rows)) },
          { label: 'Số giao dịch trong tháng', value: `${rows.length} khoản` },
          { label: 'Lần chuyển gần nhất', value: dateLabel(rows[0]?.date ?? null) },
        ];
      case 'fund': {
        const history = this.entries()
          .filter((row) => row.kind === 'fund' && row.date.slice(0, 7) <= this.month())
          .sort((a, b) => b.date.localeCompare(a.date) || (BigInt(a.id) > BigInt(b.id) ? -1 : 1));
        const [latest, previous] = history;
        return [
          {
            label: 'Số dư gần nhất đến cuối kỳ',
            value: latest ? moneyLabel(moneyMinor(latest.amount)!) : 'Chưa có dữ liệu',
          },
          { label: 'Ngày xác nhận số dư', value: dateLabel(latest?.date ?? null) },
          {
            label: 'Thay đổi so với lần trước',
            value:
              latest && previous
                ? moneyLabel(moneyMinor(latest.amount)! - moneyMinor(previous.amount)!)
                : '—',
          },
        ];
      }
      case 'bills':
        return [
          {
            label: 'Đã đến hạn trong tháng',
            value: `${rows.filter((row) => row.date <= todayDate()).length} khoản`,
          },
          {
            label: 'Đã trả đủ đúng hạn',
            value: `${rows.filter((row) => row.kind === 'bills' && row.paymentStatus === 'FULLY_PAID' && row.fullyPaidAt && row.fullyPaidAt <= row.date).length} khoản`,
          },
          {
            label: 'Sắp đến hạn trong tháng',
            value: `${rows.filter((row) => row.kind === 'bills' && row.date > todayDate() && row.paymentStatus !== 'FULLY_PAID').length} khoản`,
          },
        ];
    }
  });
  category(row: FinancialEntry): string {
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
    return !row.fullyPaidAt
      ? 'Đã trả đủ · Chưa rõ ngày'
      : row.fullyPaidAt <= row.date
        ? 'Đúng hạn'
        : 'Trễ hạn';
  }
  async load(preservePage = false): Promise<void> {
    if (this.destroyed || !this.serverActive()) return;
    const month = this.month(),
      resource = this.resourceKey(),
      status = this.billStatus();
    if (this.loadBusy() && this.requestedMonth === month && this.requestedResource === resource)
      return;
    const revision = ++this.loadRevision;
    const current = () =>
      !this.destroyed &&
      revision === this.loadRevision &&
      month === this.month() &&
      resource === this.resourceKey() &&
      this.serverActive();
    this.requestedMonth = month;
    this.requestedResource = resource;
    this.loadBusy.set(true);
    this.loadFailure.set(null);
    this.savedEntries.set([]);
    this.savedBills.set([]);
    this.loadedMonth.set(null);
    this.loadedResource.set(null);
    this.loadProgress.set({ loaded: 0, total: 0 });
    if (!preservePage) this.pageIndex.set(0);
    try {
      const progress = (loaded: number, total: number) => {
        if (current()) this.loadProgress.set({ loaded, total });
      };
      if (resource.startsWith('bills:')) {
        const rows = await this.bills.listMonth(month, status, current, progress);
        if (rows && current()) {
          this.savedBills.set(rows);
          this.loadedMonth.set(month);
          this.loadedResource.set(resource);
        }
      } else {
        const rows = await this.transactions.listMonth(month, current, progress);
        if (rows && current()) {
          this.savedEntries.set(rows);
          this.loadedMonth.set(month);
          this.loadedResource.set(resource);
        }
      }
    } catch (error: unknown) {
      if (current()) this.loadFailure.set(this.failure(error));
    } finally {
      if (!this.destroyed && revision === this.loadRevision) this.loadBusy.set(false);
    }
  }
  async save(input: FinancialEntryInput, id?: number | string): Promise<boolean> {
    if (!this.serverActive() || this.loading() || this.saving() || this.destroyed) return false;
    this.saving.set(true);
    this.error.set(null);
    this.notice.set(null);
    this.actionFailure.set(null);
    try {
      if (input.kind === 'bills') {
        const current = this.editingBill();
        if (id !== undefined && (typeof id !== 'string' || !current || current.id !== id))
          throw new BillError(
            'EDITOR_EXPIRED',
            'Hãy mở lại khoản phải thanh toán để lấy dữ liệu mới nhất.',
          );
        const next = {
          billName: input.description,
          amountDue: input.amount,
          dueDate: input.date,
          paymentStatus: input.paymentStatus,
          fullyPaidAt: input.fullyPaidAt,
        };
        const row =
          id === undefined
            ? await this.bills.create(next)
            : await this.bills.update(current!, next);
        if (this.destroyed) return false;
        this.kind.set('bills');
        this.month.set(row.dueDate.slice(0, 7));
        this.billStatus.set('');
        this.search.set('');
        this.closeDetail();
        this.closeEditor();
        this.notice.set(
          id === undefined ? 'Đã lưu khoản phải thanh toán.' : 'Đã cập nhật khoản phải thanh toán.',
        );
        await this.load();
        return true;
      }
      if (isTransactionKind(input.kind)) {
        const next = {
          transactionDate: input.date,
          transactionType:
            input.kind === 'income'
              ? 'INCOME'
              : input.kind === 'expense'
                ? 'EXPENSE'
                : ('INTERNAL_TRANSFER' as const),
          amount: input.amount,
          isEssential: input.kind === 'expense' ? input.isEssential : null,
          description: input.description || null,
        } as const;
        const current = this.editingTransaction();
        if (id !== undefined && (typeof id !== 'string' || !current || current.id !== id))
          throw new FinancialTransactionError(
            'EDITOR_EXPIRED',
            'Hãy mở lại giao dịch để tải thông tin mới nhất trước khi sửa.',
          );
        const row =
          id === undefined
            ? await this.transactions.create(next)
            : await this.transactions.update(current!, next);
        if (this.destroyed) return false;
        this.month.set(row.transactionDate.slice(0, 7));
        this.kind.set(
          row.transactionType === 'INCOME'
            ? 'income'
            : row.transactionType === 'EXPENSE'
              ? 'expense'
              : this.kind() === 'income'
                ? 'income'
                : 'expense',
        );
        this.search.set('');
        this.closeDetail();
        this.closeEditor();
        this.notice.set(
          id === undefined ? 'Đã lưu giao dịch vào tài khoản của bạn.' : 'Đã cập nhật giao dịch.',
        );
        await this.load();
        return true;
      }
      return false;
    } catch (error: unknown) {
      if (!this.destroyed) {
        this.actionFailure.set(this.failure(error));
        this.error.set(error instanceof Error ? error.message : 'Không cập nhật được bản ghi.');
      }
      return false;
    } finally {
      if (!this.destroyed) this.saving.set(false);
    }
  }
  async remove(id: number | string): Promise<boolean> {
    if (!isTransactionKind(this.kind()) || typeof id !== 'string') return false;
    if (this.loading() || this.saving() || this.destroyed) return false;
    this.saving.set(true);
    this.error.set(null);
    this.notice.set(null);
    this.actionFailure.set(null);
    try {
      if (typeof id === 'string') {
        if (this.editorId() === id) this.closeEditor();
        if (this.detailId() === id) this.closeDetail();
        await this.transactions.remove(id);
        if (this.destroyed) return false;
        this.notice.set('Đã xóa giao dịch.');
        await this.load(true);
        return true;
      }
      return false;
    } catch (error: unknown) {
      if (!this.destroyed) {
        this.actionFailure.set(this.failure(error));
        this.error.set(
          error instanceof Error ? error.message : 'Không xóa được bản ghi. Vui lòng thử lại.',
        );
      }
      return false;
    } finally {
      if (!this.destroyed) this.saving.set(false);
    }
  }
  ngOnDestroy(): void {
    this.destroyed = true;
    ++this.loadRevision;
    ++this.detailRevision;
    ++this.editorRevision;
    this.editingTransaction.set(null);
    this.editingBill.set(null);
    this.billDetail.set(null);
    this.savedBills.set([]);
    this.entries.set([]);
    this.savedEntries.set([]);
  }
  setSearch(value: string): void {
    this.search.set(value);
    this.pageIndex.set(0);
  }
  closeDetail(): void {
    ++this.detailRevision;
    this.detail.set(null);
    this.billDetail.set(null);
    this.detailFailure.set(null);
    this.detailLoading.set(false);
    this.detailId.set(null);
  }
  closeEditor(): void {
    ++this.editorRevision;
    this.editorId.set(null);
    this.editingTransaction.set(null);
    this.editingBill.set(null);
    this.editorLoading.set(false);
    this.editorFailure.set(null);
  }
  async loadEditor(id: string): Promise<FinancialEntry | null> {
    if (this.destroyed || this.saving() || !this.serverActive()) return null;
    this.closeEditor();
    this.editorId.set(id);
    this.editorLoading.set(true);
    const revision = this.editorRevision;
    try {
      if (this.kind() === 'bills') {
        const row = await this.bills.getById(id);
        if (this.destroyed || revision !== this.editorRevision) return null;
        this.editingBill.set(row);
        return billEntry(row);
      }
      const row = await this.transactions.getById(id);
      if (this.destroyed || revision !== this.editorRevision) return null;
      this.editingTransaction.set(row);
      const common = {
        id: row.id,
        date: row.transactionDate,
        amount: row.amount,
        description: row.description ?? '',
      };
      return row.transactionType === 'EXPENSE'
        ? { ...common, kind: 'expense', isEssential: row.isEssential }
        : { ...common, kind: row.transactionType === 'INCOME' ? 'income' : 'transfer' };
    } catch (error: unknown) {
      if (!this.destroyed && revision === this.editorRevision)
        this.editorFailure.set(this.failure(error));
      return null;
    } finally {
      if (!this.destroyed && revision === this.editorRevision) this.editorLoading.set(false);
    }
  }
  async openDetail(id: string): Promise<void> {
    if (this.destroyed || !this.serverActive()) return;
    this.closeDetail();
    this.detailId.set(id);
    this.detailLoading.set(true);
    const revision = this.detailRevision;
    try {
      if (this.kind() === 'bills') {
        const row = await this.bills.getById(id);
        if (!this.destroyed && revision === this.detailRevision) this.billDetail.set(row);
        return;
      }
      const row = await this.transactions.getById(id);
      if (!this.destroyed && revision === this.detailRevision) this.detail.set(row);
    } catch (error: unknown) {
      if (!this.destroyed && revision === this.detailRevision)
        this.detailFailure.set(this.failure(error));
    } finally {
      if (!this.destroyed && revision === this.detailRevision) this.detailLoading.set(false);
    }
  }
  private failure(error: unknown): FinancialTransactionError {
    return error instanceof FinancialTransactionError
      ? error
      : new FinancialTransactionError(
          'UNKNOWN_ERROR',
          error instanceof Error ? error.message : 'Không xử lý được dữ liệu tài chính.',
        );
  }
}
