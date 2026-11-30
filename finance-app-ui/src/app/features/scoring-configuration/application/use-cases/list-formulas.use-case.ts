import { FormulaError } from '../../domain/errors/formula-error';
import { Formula } from '../../domain/models/formula';
import { FormulaRepository } from '../../domain/repositories/formula.repository';

export class ListFormulasUseCase {
  constructor(private readonly repository: FormulaRepository) {}
  execute(code: string | null = null): Promise<readonly Formula[]> {
    if (code !== null && (!code.trim() || [...code.trim()].length > 100)) {
      throw new FormulaError(
        'INVALID_FILTER',
        'Mã công thức cần lọc phải có nội dung và tối đa 100 ký tự.',
      );
    }
    return this.repository.getAll(code?.trim() ?? null);
  }
}
