import { Criterion, CreateCriterionInput } from '../models/criterion';

export abstract class CriteriaRepository {
  abstract getAll(): Promise<readonly Criterion[]>;
  abstract create(input: CreateCriterionInput): Promise<Criterion>;
}
