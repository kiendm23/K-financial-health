import {
  decodeRuleJson,
  toScoringRule,
} from '../../../scoring-rules/infrastructure/http/scoring-rule-json';
import { ScoringRuleHttpDto } from '../../../scoring-rules/infrastructure/http/scoring-rule-http.dto';
import { ScoringModelError } from '../../domain/errors/scoring-model-error';
import {
  ModelConfigurationIssue,
  ModelValidationReport,
  ValidatedConfiguration,
  ValidatedCriterion,
  ValidatedIndicator,
} from '../../domain/models/model-validation';
import { ModelVersionStatus } from '../../domain/models/scoring-model';

function object(value: unknown): Record<string, unknown> {
  if (typeof value !== 'object' || value === null || Array.isArray(value))
    throw Error('Expected object');
  return value as Record<string, unknown>;
}
function text(value: unknown): string {
  if (typeof value !== 'string') throw Error('Expected text');
  return value;
}
function nullableText(value: unknown): string | null {
  return value === null ? null : text(value);
}
function id(value: unknown): number {
  const number = typeof value === 'string' && /^\d+$/.test(value) ? Number(value) : NaN;
  if (!Number.isSafeInteger(number) || number <= 0) throw Error('Invalid ID');
  return number;
}
function nullableId(value: unknown): number | null {
  if (value === null) return null;
  const number = typeof value === 'string' && /^-?\d+$/.test(value) ? Number(value) : NaN;
  if (!Number.isSafeInteger(number)) throw Error('Invalid issue ID');
  // An invalid legacy ID is diagnostic data, not a reason to hide the entire report.
  return number;
}
function list(value: unknown): readonly unknown[] {
  if (!Array.isArray(value)) throw Error('Expected array');
  return value;
}
function decimal(value: unknown): string {
  const raw = text(value);
  if (!/^-?(?:0|[1-9]\d*)(?:\.\d+)?(?:[eE][+-]?\d+)?$/.test(raw)) throw Error('Invalid decimal');
  // Display the exact value; only remove redundant trailing fractional zeros.
  return raw.includes('.') && !/[eE]/.test(raw) ? raw.replace(/0+$/, '').replace(/\.$/, '') : raw;
}
function rule(value: unknown) {
  return toScoringRule(object(value) as unknown as ScoringRuleHttpDto);
}
function indicator(value: unknown): ValidatedIndicator {
  const dto = object(value);
  return {
    modelIndicatorId: id(dto['modelIndicatorId']),
    indicatorId: id(dto['indicatorId']),
    code: text(dto['code']),
    name: text(dto['name']),
    unit: text(dto['unit']),
    valueType: text(dto['valueType']),
    measurementRole: text(dto['measurementRole']),
    description: nullableText(dto['description']),
    scoringRule: rule(dto['scoringRule']),
  };
}
function criterion(value: unknown): ValidatedCriterion {
  const dto = object(value);
  return {
    modelCriterionId: id(dto['modelCriterionId']),
    criterionId: id(dto['criterionId']),
    code: text(dto['code']),
    name: text(dto['name']),
    status: text(dto['status']),
    description: nullableText(dto['description']),
    weight: decimal(dto['weight']),
    scoringRule: rule(dto['scoringRule']),
    indicators: list(dto['indicators']).map(indicator),
  };
}
function configuration(value: unknown): ValidatedConfiguration {
  const dto = object(value),
    status = text(dto['status']);
  if (!['DRAFT', 'PUBLISHED', 'RETIRED'].includes(status)) throw Error('Invalid status');
  return {
    id: id(dto['id']),
    versionCode: text(dto['versionCode']),
    name: text(dto['name']),
    status: status as ModelVersionStatus,
    description: nullableText(dto['description']),
    createdAt: text(dto['createdAt']),
    publishedAt: nullableText(dto['publishedAt']),
    criteria: list(dto['criteria']).map(criterion),
  };
}
function issue(value: unknown): ModelConfigurationIssue {
  const dto = object(value);
  return {
    code: text(dto['code']),
    message: text(dto['message']),
    path: text(dto['path']),
    field: text(dto['field']),
    modelCriterionId: nullableId(dto['modelCriterionId']),
    criterionCode: nullableText(dto['criterionCode']),
    modelIndicatorId: nullableId(dto['modelIndicatorId']),
    indicatorCode: nullableText(dto['indicatorCode']),
    expectedValue: dto['expectedValue'] ?? null,
    actualValue: dto['actualValue'] ?? null,
  };
}
export function readModelValidation(raw: string, requestedId: number): ModelValidationReport {
  try {
    const dto = object(decodeRuleJson(raw));
    if (typeof dto['valid'] !== 'boolean') throw Error('Missing valid');
    const modelVersionId = id(dto['modelVersionId']),
      valid = dto['valid'];
    if (modelVersionId !== requestedId) throw Error('Wrong version');
    const errors = list(dto['errors']).map(issue);
    const tree = valid ? configuration(dto['configuration']) : null;
    if (
      (valid && (errors.length > 0 || tree?.id !== modelVersionId)) ||
      (!valid && (dto['configuration'] !== null || errors.length === 0))
    )
      throw Error('Inconsistent report');
    return {
      modelVersionId,
      valid,
      totalWeight: decimal(dto['totalWeight']),
      configuration: tree,
      errors,
    };
  } catch {
    throw new ScoringModelError(
      'INVALID_RESPONSE',
      'Không đọc được kết quả kiểm tra cấu hình từ máy chủ. Vui lòng thử lại.',
    );
  }
}
