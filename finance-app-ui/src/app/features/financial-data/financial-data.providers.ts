import { inject, Provider } from '@angular/core';
import { BillUseCases } from './application/bill.use-cases';
import { BillRepository } from './domain/bill.repository';
import { HttpBillRepository } from './infrastructure/http/http-bill.repository';
import { FinancialDataFacade } from './presentation/state/financial-data.facade';
import { FinancialTransactionRepository } from './domain/financial-transaction.repository';
import { HttpFinancialTransactionRepository } from './infrastructure/http/http-financial-transaction.repository';
import { FinancialTransactionUseCases } from './application/financial-transaction.use-cases';

export const FINANCIAL_DATA_PROVIDERS: Provider[] = [
  { provide: FinancialTransactionRepository, useClass: HttpFinancialTransactionRepository },
  {
    provide: FinancialTransactionUseCases,
    useFactory: () => new FinancialTransactionUseCases(inject(FinancialTransactionRepository)),
  },
  { provide: BillRepository, useClass: HttpBillRepository },
  { provide: BillUseCases, useFactory: () => new BillUseCases(inject(BillRepository)) },
  FinancialDataFacade,
];
