import { ScoringRuleError } from '../domain/errors/scoring-rule-error';
import { CreateScoringRuleInput, MAX_RULE_VERSION } from '../domain/models/scoring-rule';
import { ScoringRuleRepository } from '../domain/repositories/scoring-rule.repository';
import { compareDecimal, pointDecimal } from '../domain/validation/rule-decimal';
import { normalizeRuleParameters } from '../domain/validation/rule-parameters';
import { RULE_IMPLEMENTATIONS } from '../domain/models/scoring-rule';

export function normalizeRuleInput(input: CreateScoringRuleInput): CreateScoringRuleInput {
  const code = input.code.trim();
  if (!code || [...code].length > 100)
    throw new ScoringRuleError('VALIDATION_ERROR', 'Mã quy tắc bắt buộc, tối đa 100 ký tự.');
  if (!Number.isInteger(input.version) || input.version < 1 || input.version > MAX_RULE_VERSION)
    throw new ScoringRuleError(
      'VALIDATION_ERROR',
      'Phiên bản phải là số nguyên từ 1 đến ' + MAX_RULE_VERSION + '.',
    );
  if (!Object.hasOwn(RULE_IMPLEMENTATIONS, input.ruleType))
    throw new ScoringRuleError('VALIDATION_ERROR', 'Loại quy tắc không hợp lệ.');
  const parameters = normalizeRuleParameters(input.ruleType, input.parameters);
  if (input.ruleType !== 'LINEAR_INTERPOLATION') {
    if (input.points.length)
      throw new ScoringRuleError(
        'VALIDATION_ERROR',
        'Quy tắc tạo điểm tiêu chí không nhận điểm neo.',
      );
    return {
      code,
      version: input.version,
      description: input.description?.trim() || null,
      ruleType: input.ruleType,
      parameters,
      points: [],
    };
  }
  if (input.points.length < 2)
    throw new ScoringRuleError('VALIDATION_ERROR', 'Quy tắc cần ít nhất hai điểm neo.');
  const points = input.points.map((p) => ({
    inputValue: pointDecimal(p.inputValue, 'input'),
    scoreValue: pointDecimal(p.scoreValue, 'score'),
  }));
  if (new Set(points.map((p) => p.inputValue)).size !== points.length)
    throw new ScoringRuleError(
      'VALIDATION_ERROR',
      'Các điểm neo không được trùng giá trị đặc trưng.',
    );
  return {
    code,
    version: input.version,
    description: input.description?.trim() || null,
    ruleType: input.ruleType,
    parameters,
    points: [...points].sort((a, b) => compareDecimal(a.inputValue, b.inputValue)),
  };
}

export class ScoringRuleUseCases {
  constructor(private readonly repository: ScoringRuleRepository) {}
  list() {
    return this.repository.getAll();
  }
  get(id: number) {
    if (!Number.isSafeInteger(id) || id <= 0)
      throw new ScoringRuleError('INVALID_ID', 'ID quy tắc không hợp lệ.');
    return this.repository.getById(id);
  }
  create(input: CreateScoringRuleInput) {
    return this.repository.create(normalizeRuleInput(input));
  }
}
