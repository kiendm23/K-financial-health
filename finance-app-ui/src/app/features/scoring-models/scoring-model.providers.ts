import { inject, makeEnvironmentProviders } from '@angular/core';
import { provideScoringRules } from '../scoring-rules/scoring-rule.providers';
import { ListCriteriaUseCase } from '../scoring-configuration/application/use-cases/list-criteria.use-case';
import { ListIndicatorsUseCase } from '../scoring-configuration/application/use-cases/list-indicators.use-case';
import { ListFormulasUseCase } from '../scoring-configuration/application/use-cases/list-formulas.use-case';
import { CriteriaRepository } from '../scoring-configuration/domain/repositories/criteria.repository';
import { IndicatorRepository } from '../scoring-configuration/domain/repositories/indicator.repository';
import { FormulaRepository } from '../scoring-configuration/domain/repositories/formula.repository';
import { HttpCriteriaRepository } from '../scoring-configuration/infrastructure/repositories/http-criteria.repository';
import { HttpIndicatorRepository } from '../scoring-configuration/infrastructure/repositories/http-indicator.repository';
import { HttpFormulaRepository } from '../scoring-configuration/infrastructure/repositories/http-formula.repository';
import { ScoringModelUseCases } from './application/scoring-model.use-cases';
import { ScoringModelRepository } from './domain/repositories/scoring-model.repository';
import { HttpScoringModelRepository } from './infrastructure/repositories/http-scoring-model.repository';

export function provideScoringModels() {
  return makeEnvironmentProviders([
    provideScoringRules(),
    { provide: ScoringModelRepository, useClass: HttpScoringModelRepository },
    {
      provide: ScoringModelUseCases,
      useFactory: () => new ScoringModelUseCases(inject(ScoringModelRepository)),
    },
    { provide: CriteriaRepository, useClass: HttpCriteriaRepository },
    { provide: IndicatorRepository, useClass: HttpIndicatorRepository },
    { provide: FormulaRepository, useClass: HttpFormulaRepository },
    {
      provide: ListCriteriaUseCase,
      useFactory: () => new ListCriteriaUseCase(inject(CriteriaRepository)),
    },
    {
      provide: ListIndicatorsUseCase,
      useFactory: () => new ListIndicatorsUseCase(inject(IndicatorRepository)),
    },
    {
      provide: ListFormulasUseCase,
      useFactory: () => new ListFormulasUseCase(inject(FormulaRepository)),
    },
  ]);
}
