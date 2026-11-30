import { CreateIndicatorInput, Indicator } from '../../domain/models/indicator';
import { IndicatorRepository } from '../../domain/repositories/indicator.repository';

export class CreateIndicatorUseCase {
  constructor(private readonly repository: IndicatorRepository) {}
  execute(criterionId: number, input: CreateIndicatorInput): Promise<Indicator> {
    return this.repository.create(criterionId, {
      code: input.code.trim(),
      name: input.name.trim(),
      unit: input.unit.trim(),
      valueType: input.valueType,
      measurementRole: input.measurementRole,
      description: input.description?.trim() || null,
    });
  }
}
