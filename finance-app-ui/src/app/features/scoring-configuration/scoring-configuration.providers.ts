import { inject, makeEnvironmentProviders } from '@angular/core';
import { CreateCriterionUseCase } from './application/use-cases/create-criterion.use-case';
import { ListCriteriaUseCase } from './application/use-cases/list-criteria.use-case';
import { CriteriaRepository } from './domain/repositories/criteria.repository';
import { HttpCriteriaRepository } from './infrastructure/repositories/http-criteria.repository';
import { CriteriaFacade } from './presentation/state/criteria.facade';

export function provideScoringConfiguration() {
  return makeEnvironmentProviders([
    { provide: CriteriaRepository, useClass: HttpCriteriaRepository },
    {
      provide: ListCriteriaUseCase,
      useFactory: () => new ListCriteriaUseCase(inject(CriteriaRepository)),
    },
    {
      provide: CreateCriterionUseCase,
      useFactory: () => new CreateCriterionUseCase(inject(CriteriaRepository)),
    },
    CriteriaFacade,
  ]);
}
