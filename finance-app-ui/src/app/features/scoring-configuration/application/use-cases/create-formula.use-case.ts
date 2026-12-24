import { validateExpressionContract } from '../../domain/models/formula-expression';
import { FormulaError } from '../../domain/errors/formula-error';
import {
  CreateFormulaInput,
  Formula,
  FORMULA_IMPLEMENTATION_KEYS,
  MAX_FORMULA_VERSION,
} from '../../domain/models/formula';
import { FormulaRepository } from '../../domain/repositories/formula.repository';
import { validateFormulaSchema } from '../../domain/validation/formula-schema';

export class CreateFormulaUseCase {
  constructor(private readonly repository: FormulaRepository) {}
  execute(input: CreateFormulaInput): Promise<Formula> {
    const code = input.code.trim();
    if (!code || [...code].length > 100)
      throw new FormulaError('INVALID_CODE', 'Mã công thức phải có nội dung và tối đa 100 ký tự.');
    if (
      !Number.isInteger(input.version) ||
      input.version < 1 ||
      input.version > MAX_FORMULA_VERSION
    ) {
      throw new FormulaError(
        'INVALID_VERSION',
        'Phiên bản phải là số nguyên từ 1 đến ' + MAX_FORMULA_VERSION + '.',
      );
    }
    if (!input.expression.trim())
      throw new FormulaError('INVALID_EXPRESSION', 'Vui lòng nhập biểu thức.');
    if (!(FORMULA_IMPLEMENTATION_KEYS as readonly string[]).includes(input.implementationKey)) {
      throw new FormulaError('INVALID_IMPLEMENTATION', 'Vui lòng chọn bộ xử lý được hỗ trợ.');
    }
    const inputSchema = validateFormulaSchema(input.inputSchema);
    validateExpressionContract(input.expression, inputSchema);
    return this.repository.create({
      code,
      version: input.version,
      expression: input.expression.trim(),
      implementationKey: input.implementationKey,
      inputSchema,
      description: input.description?.trim() || null,
    });
  }
}
