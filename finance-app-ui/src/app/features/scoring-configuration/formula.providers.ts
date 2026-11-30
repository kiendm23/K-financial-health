import { inject, makeEnvironmentProviders } from '@angular/core';
import { CreateFormulaUseCase } from './application/use-cases/create-formula.use-case';
import { GetFormulaUseCase } from './application/use-cases/get-formula.use-case';
import { ListFormulasUseCase } from './application/use-cases/list-formulas.use-case';
import { FormulaRepository } from './domain/repositories/formula.repository';
import { HttpFormulaRepository } from './infrastructure/repositories/http-formula.repository';
import { FormulasFacade } from './presentation/state/formulas.facade';

export function provideFormulas() {
  return makeEnvironmentProviders([
    { provide: FormulaRepository, useClass: HttpFormulaRepository },
    {
      provide: ListFormulasUseCase,
      useFactory: () => new ListFormulasUseCase(inject(FormulaRepository)),
    },
    {
      provide: GetFormulaUseCase,
      useFactory: () => new GetFormulaUseCase(inject(FormulaRepository)),
    },
    {
      provide: CreateFormulaUseCase,
      useFactory: () => new CreateFormulaUseCase(inject(FormulaRepository)),
    },
    FormulasFacade,
  ]);
}
