import {
  FinancialTransaction,
  TransactionInput,
  TransactionPage,
  TransactionQuery,
  TransactionUpdate,
} from './financial-transaction';

export abstract class FinancialTransactionRepository {
  abstract create(input: TransactionInput): Promise<FinancialTransaction>;
  abstract list(query: TransactionQuery): Promise<TransactionPage>;
  abstract getById(id: string): Promise<FinancialTransaction>;
  abstract update(id: string, input: TransactionUpdate): Promise<FinancialTransaction>;
  abstract remove(id: string): Promise<void>;
}
