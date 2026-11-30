import { Indicator } from '../../domain/models/indicator';
import { IndicatorRepository } from '../../domain/repositories/indicator.repository';

export class ListIndicatorsUseCase {
  constructor(private readonly repository: IndicatorRepository) {}
  execute(criterionId: number): Promise<readonly Indicator[]> {
    return this.repository.getByCriterion(criterionId);
  }
}
