import { CreateIndicatorInput, Indicator } from '../models/indicator';

export abstract class IndicatorRepository {
  abstract getByCriterion(criterionId: number): Promise<readonly Indicator[]>;
  abstract create(criterionId: number, input: CreateIndicatorInput): Promise<Indicator>;
}
