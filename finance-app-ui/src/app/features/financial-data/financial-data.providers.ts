import { inject, Provider } from '@angular/core';
import { FinancialDataUseCases } from './application/financial-data.use-cases';
import { FinancialDataRepository } from './domain/financial-data.repository';
import { InMemoryFinancialDataRepository } from './infrastructure/in-memory-financial-data.repository';
import { FinancialDataFacade } from './presentation/state/financial-data.facade';

export const FINANCIAL_DATA_PROVIDERS: Provider[] = [
  { provide: FinancialDataRepository, useClass: InMemoryFinancialDataRepository },
  {
    provide: FinancialDataUseCases,
    useFactory: () => new FinancialDataUseCases(inject(FinancialDataRepository)),
  },
  FinancialDataFacade,
];
