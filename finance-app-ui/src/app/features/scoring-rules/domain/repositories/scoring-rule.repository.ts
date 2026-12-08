import { CreateScoringRuleInput, ScoringRule } from '../models/scoring-rule';

export abstract class ScoringRuleRepository {
  abstract getAll(): Promise<readonly ScoringRule[]>;
  abstract getById(id: number): Promise<ScoringRule>;
  abstract create(input: CreateScoringRuleInput): Promise<ScoringRule>;
}
