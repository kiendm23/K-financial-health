import { ActivationStatus, Criterion, CreateCriterionInput } from '../models/criterion';

export abstract class CriteriaRepository {
  abstract getAll(status?: ActivationStatus | null): Promise<readonly Criterion[]>;
  abstract create(input: CreateCriterionInput): Promise<Criterion>;
}
