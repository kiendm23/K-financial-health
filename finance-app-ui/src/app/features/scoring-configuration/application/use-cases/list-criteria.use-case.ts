import { ActivationStatus, Criterion } from '../../domain/models/criterion';
import { CriteriaRepository } from '../../domain/repositories/criteria.repository';

export class ListCriteriaUseCase {
  constructor(private readonly repository: CriteriaRepository) {}

  execute(status: ActivationStatus | null = null): Promise<readonly Criterion[]> {
    return this.repository.getAll(status);
  }
}
