import { CreateFormulaInput, Formula } from '../models/formula';

export abstract class FormulaRepository {
  abstract getAll(code?: string | null): Promise<readonly Formula[]>;
  abstract getById(id: number): Promise<Formula>;
  abstract create(input: CreateFormulaInput): Promise<Formula>;
}
