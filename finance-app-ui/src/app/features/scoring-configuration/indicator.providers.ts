import { inject, makeEnvironmentProviders } from '@angular/core';
import { ListIndicatorsUseCase } from './application/use-cases/list-indicators.use-case';
import { CreateIndicatorUseCase } from './application/use-cases/create-indicator.use-case';
import { IndicatorRepository } from './domain/repositories/indicator.repository';
import { HttpIndicatorRepository } from './infrastructure/repositories/http-indicator.repository';
import { IndicatorsFacade } from './presentation/state/indicators.facade';

export function provideIndicators() {
  return makeEnvironmentProviders([
    { provide: IndicatorRepository, useClass: HttpIndicatorRepository },
    {
      provide: ListIndicatorsUseCase,
      useFactory: () => new ListIndicatorsUseCase(inject(IndicatorRepository)),
    },
    {
      provide: CreateIndicatorUseCase,
      useFactory: () => new CreateIndicatorUseCase(inject(IndicatorRepository)),
    },
    IndicatorsFacade,
  ]);
}
