import { Criterion, CreateCriterionInput } from '../../domain/models/criterion';
import { CriteriaRepository } from '../../domain/repositories/criteria.repository';

export class CreateCriterionUseCase {
  constructor(private readonly repository: CriteriaRepository) {}

  execute(input: CreateCriterionInput): Promise<Criterion> {
    return this.repository.create({
      code: input.code.trim(),
      name: input.name.trim(),
      status: input.status,
      description: input.description?.trim() || null,
    });
  }
}
