import { FormulaError } from '../../domain/errors/formula-error';
import { Formula } from '../../domain/models/formula';
import { FormulaRepository } from '../../domain/repositories/formula.repository';

export class GetFormulaUseCase {
  constructor(private readonly repository: FormulaRepository) {}
  execute(id: number): Promise<Formula> {
    if (!Number.isSafeInteger(id) || id <= 0) {
      throw new FormulaError('INVALID_ID', 'ID công thức không hợp lệ.');
    }
    return this.repository.getById(id);
  }
}
