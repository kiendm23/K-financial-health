import { FinancialEntry, PaymentStatus } from './financial-entry';
import { FinancialTransactionError } from './financial-transaction';

export interface BillInput {
  readonly billName: string;
  readonly amountDue: string;
  readonly dueDate: string;
  readonly paymentStatus: PaymentStatus;
  readonly fullyPaidAt: string | null;
}
export interface Bill extends BillInput {
  readonly id: string;
  readonly userId: string;
  readonly importJobId: string | null;
  readonly source: string;
  readonly createdAt: string;
  readonly updatedAt: string;
}
export type BillUpdate = Partial<BillInput>;
export interface BillQuery {
  readonly fromDate: string;
  readonly toDate: string;
  readonly page: number;
  readonly size: number;
  readonly paymentStatus?: PaymentStatus;
}
export interface BillPage {
  readonly items: readonly Bill[];
  readonly page: number;
  readonly size: number;
  readonly totalElements: number;
  readonly totalPages: number;
}
export class BillError extends FinancialTransactionError {}
export function billEntry(row: Bill): FinancialEntry {
  return {
    kind: 'bills',
    id: row.id,
    date: row.dueDate,
    amount: row.amountDue,
    description: row.billName,
    paymentStatus: row.paymentStatus,
    fullyPaidAt: row.fullyPaidAt,
  };
}
