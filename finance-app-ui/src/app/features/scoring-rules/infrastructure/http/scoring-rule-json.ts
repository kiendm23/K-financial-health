import { ScoringRuleError } from '../../domain/errors/scoring-rule-error';
import {
  CreateScoringRuleInput,
  ScoringRule,
  RULE_IMPLEMENTATIONS,
  ScoringRuleType,
} from '../../domain/models/scoring-rule';
import { normalizeRuleParameters, ruleRatio } from '../../domain/validation/rule-parameters';
import { pointDecimal } from '../../domain/validation/rule-decimal';
import { ScoringRuleHttpDto } from './scoring-rule-http.dto';

/** Match entire JSON strings first so numeric-looking text inside strings is untouched. */
export function decodeRuleJson(text: string): unknown {
  const preserved = text.replace(
    /("(?:[^"\\]|\\.)*")|(-?(?:0|[1-9]\d*)(?:\.\d+)?(?:[eE][+-]?\d+)?)/g,
    (token: string, quoted: string | undefined) => (quoted ? token : JSON.stringify(token)),
  );
  try {
    return JSON.parse(preserved) as unknown;
  } catch {
    throw new ScoringRuleError('INVALID_RESPONSE', 'Phản hồi quy tắc từ máy chủ không hợp lệ.');
  }
}
function integer(raw: string): number {
  const value = Number(raw);
  if (!Number.isSafeInteger(value) || value <= 0)
    throw new ScoringRuleError(
      'INVALID_RESPONSE',
      'ID hoặc phiên bản trong phản hồi không hợp lệ.',
    );
  return value;
}
export function toScoringRule(dto: ScoringRuleHttpDto): ScoringRule {
  if (!Object.hasOwn(RULE_IMPLEMENTATIONS, dto.ruleType))
    throw new ScoringRuleError('INVALID_RESPONSE', 'Máy chủ trả loại quy tắc chưa được hỗ trợ.');
  const type = dto.ruleType as ScoringRuleType;
  return {
    id: integer(dto.id),
    code: dto.code,
    version: integer(dto.version),
    ruleType: type,
    implementationKey: dto.implementationKey,
    parameters: normalizeRuleParameters(type, dto.parameters ?? null),
    description: dto.description ?? null,
    points: dto.points.map((p) => ({
      id: integer(p.id),
      inputValue: pointDecimal(p.inputValue, 'input'),
      scoreValue: pointDecimal(p.scoreValue, 'score'),
    })),
  };
}
export function encodeRuleJson(input: CreateScoringRuleInput): string {
  const metadata = JSON.stringify({
    code: input.code,
    version: input.version,
    ruleType: input.ruleType,
    implementationKey: RULE_IMPLEMENTATIONS[input.ruleType],
    description: input.description,
  });
  const normalized = normalizeRuleParameters(input.ruleType, input.parameters);
  const parameters =
    normalized && 'weights' in normalized
      ? '{"weights":{' +
        Object.entries(normalized.weights)
          .map(([code, weight]) => JSON.stringify(code) + ':' + ruleRatio(weight))
          .join(',') +
        '}}'
      : JSON.stringify(normalized);
  const points = input.points.map(
    (p) =>
      '{"inputValue":' +
      pointDecimal(p.inputValue, 'input') +
      ',"scoreValue":' +
      pointDecimal(p.scoreValue, 'score') +
      '}',
  );
  // Values are validated numeric tokens, not quoted strings, in the outgoing JSON.
  return (
    metadata.slice(0, -1) + ',"parameters":' + parameters + ',"points":[' + points.join(',') + ']}'
  );
}
