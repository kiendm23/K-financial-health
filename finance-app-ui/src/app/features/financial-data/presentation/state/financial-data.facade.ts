import { computed, inject, Injectable, OnDestroy, signal } from '@angular/core';
import { FinancialDataUseCases } from '../../application/financial-data.use-cases';
import {
  FinancialEntry,
  FinancialEntryInput,
  FinancialKind,
  dateLabel,
  todayDate,
} from '../../domain/financial-entry';
import { moneyLabel, moneyMinor, sumMoney } from '../../domain/money';

@Injectable()
export class FinancialDataFacade implements OnDestroy {
  private readonly useCases = inject(FinancialDataUseCases);
  private readonly entries = signal<readonly FinancialEntry[]>([]);
  private destroyed = false;
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly notice = signal<string | null>(null);
  readonly kind = signal<FinancialKind>('expense');
  readonly month = signal(todayDate().slice(0, 7));
  readonly search = signal('');
  readonly periodRows = computed(() =>
    this.entries()
      .filter((row) => row.kind === this.kind() && row.date.startsWith(this.month()))
      .sort((a, b) => b.date.localeCompare(a.date) || b.id - a.id),
  );
  readonly rows = computed(() => {
    const query = this.search().trim().toLocaleLowerCase('vi');
    return this.periodRows().filter((row) =>
      `${row.description} ${dateLabel(row.date)} ${row.amount} ${this.category(row)}`
        .toLocaleLowerCase('vi')
        .includes(query),
    );
  });
  readonly stats = computed(() => {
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
      case 'fund': {
        const history = this.entries()
          .filter((row) => row.kind === 'fund' && row.date.slice(0, 7) <= this.month())
          .sort((a, b) => b.date.localeCompare(a.date) || b.id - a.id);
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
  async load(): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const rows = await this.useCases.list();
      if (!this.destroyed) this.entries.set(rows);
    } catch {
      if (!this.destroyed) this.error.set('Không tải được dữ liệu nhập thử. Vui lòng thử lại.');
    } finally {
      if (!this.destroyed) this.loading.set(false);
    }
  }
  async save(input: FinancialEntryInput, id?: number): Promise<boolean> {
    if (this.loading() || this.saving() || this.destroyed) return false;
    this.saving.set(true);
    this.error.set(null);
    this.notice.set(null);
    try {
      const row = await this.useCases.save(input, id);
      if (this.destroyed) return false;
      this.entries.update((rows) =>
        id === undefined ? [...rows, row] : rows.map((item) => (item.id === id ? row : item)),
      );
      this.month.set(row.date.slice(0, 7));
      this.search.set('');
      this.notice.set('Đã cập nhật bản nhập thử. Dữ liệu chưa được lưu lên máy chủ.');
      return true;
    } catch (error: unknown) {
      if (!this.destroyed)
        this.error.set(error instanceof Error ? error.message : 'Không cập nhật được bản ghi.');
      return false;
    } finally {
      if (!this.destroyed) this.saving.set(false);
    }
  }
  async remove(id: number): Promise<boolean> {
    if (this.loading() || this.saving() || this.destroyed) return false;
    this.saving.set(true);
    this.error.set(null);
    this.notice.set(null);
    try {
      await this.useCases.remove(id);
      if (this.destroyed) return false;
      this.entries.update((rows) => rows.filter((row) => row.id !== id));
      this.notice.set('Đã xóa bản ghi khỏi bản nhập thử.');
      return true;
    } catch {
      if (!this.destroyed) this.error.set('Không xóa được bản ghi. Vui lòng thử lại.');
      return false;
    } finally {
      if (!this.destroyed) this.saving.set(false);
    }
  }
  ngOnDestroy(): void {
    this.destroyed = true;
    this.entries.set([]);
  }
}
