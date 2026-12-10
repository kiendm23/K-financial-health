export type TransactionType = 'INCOME' | 'EXPENSE' | 'INTERNAL_TRANSFER';
export interface TransactionInput {
  readonly transactionDate: string;
  readonly transactionType: TransactionType;
  readonly amount: string;
  readonly isEssential: boolean | null;
  readonly description: string | null;
}
export interface FinancialTransaction extends TransactionInput {
  /** Long IDs remain exact even above Number.MAX_SAFE_INTEGER. */
  readonly id: string;
  readonly userId: string;
  readonly importJobId: string | null;
  readonly source: string;
  readonly createdAt: string;
  readonly updatedAt: string;
}
export type TransactionUpdate = Partial<TransactionInput>;
export interface TransactionQuery {
  readonly fromDate: string;
  readonly toDate: string;
  readonly page: number;
  readonly size: number;
}
export interface TransactionPage {
  readonly items: readonly FinancialTransaction[];
  readonly page: number;
  readonly size: number;
  readonly totalElements: number;
  readonly totalPages: number;
}
export class FinancialTransactionError extends Error {
  constructor(
    readonly code: string,
    message: string,
  ) {
    super(message);
  }
}
