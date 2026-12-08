import { FinancialDataRepository } from '../domain/financial-data.repository';
import { FinancialEntry, FinancialEntryInput } from '../domain/financial-entry';

/** Temporary page-scoped adapter until financial-data APIs exist. No browser persistence. */
export class InMemoryFinancialDataRepository extends FinancialDataRepository {
  private entries: readonly FinancialEntry[] = [];
  private nextId = 1;
  override async list() {
    return this.entries.map((row) => ({ ...row }));
  }
  override async save(input: FinancialEntryInput, id?: number): Promise<FinancialEntry> {
    if (id !== undefined && !this.entries.some((row) => row.id === id && row.kind === input.kind))
      throw new Error('Bản ghi không còn tồn tại. Vui lòng tải lại danh sách.');
    const entry: FinancialEntry = { ...input, id: id ?? this.nextId++ };
    this.entries =
      id === undefined
        ? [...this.entries, entry]
        : this.entries.map((row) => (row.id === id ? entry : row));
    return { ...entry };
  }
  override async remove(id: number) {
    this.entries = this.entries.filter((row) => row.id !== id);
  }
}
