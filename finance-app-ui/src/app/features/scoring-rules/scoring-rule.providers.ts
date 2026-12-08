import { inject, makeEnvironmentProviders } from '@angular/core';
import { ScoringRuleUseCases } from './application/scoring-rule.use-cases';
import { ScoringRuleRepository } from './domain/repositories/scoring-rule.repository';
import { HttpScoringRuleRepository } from './infrastructure/repositories/http-scoring-rule.repository';

export function provideScoringRules() {
  return makeEnvironmentProviders([
    { provide: ScoringRuleRepository, useClass: HttpScoringRuleRepository },
    {
      provide: ScoringRuleUseCases,
      useFactory: () => new ScoringRuleUseCases(inject(ScoringRuleRepository)),
    },
  ]);
}
