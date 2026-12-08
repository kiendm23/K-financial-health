import { FinancialEntry, FinancialEntryInput } from './financial-entry';

export abstract class FinancialDataRepository {
  abstract list(): Promise<readonly FinancialEntry[]>;
  abstract save(input: FinancialEntryInput, id?: number): Promise<FinancialEntry>;
  abstract remove(id: number): Promise<void>;
}
