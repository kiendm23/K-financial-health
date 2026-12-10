import { Bill, BillInput, BillPage, BillQuery, BillUpdate } from './bill';

export abstract class BillRepository {
  abstract create(input: BillInput): Promise<Bill>;
  abstract list(query: BillQuery): Promise<BillPage>;
  abstract getById(id: string): Promise<Bill>;
  abstract update(id: string, input: BillUpdate): Promise<Bill>;
}
