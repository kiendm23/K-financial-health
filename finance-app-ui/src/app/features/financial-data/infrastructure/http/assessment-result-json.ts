import { AssessmentScoringResult, CriterionScoringResult, IndicatorScoringResult } from '../../domain/assessment';
import { isCalendarDate } from '../../domain/financial-entry';
import { jsonLong, jsonObject, jsonText } from './financial-transaction-json';
import { assessmentGradeFromJson } from './assessment-grade-json';

function decimal(value: unknown): string {
  const text = jsonText(value);
  const match = /^(-?)(\d+)(?:\.(\d+))?(?:[eE]([+-]?\d+))?$/.exec(text);
  if (!match || text.length > 100) throw Error('Invalid decimal');
  const exponent = Number(match[4] ?? 0);
  if (Math.abs(exponent) > 100) throw Error('Invalid exponent');
  const digits = match[2] + (match[3] ?? '');
  const position = match[2].length + exponent;
  const expanded = position <= 0 ? '0.' + '0'.repeat(-position) + digits : position >= digits.length
    ? digits + '0'.repeat(position - digits.length) : digits.slice(0, position) + '.' + digits.slice(position);
  return match[1] + expanded;
}
function bounded(value: unknown, max: number): string {
  const result = decimal(value);
  if (Number(result) < 0 || Number(result) > max) throw Error('Invalid score');
  return result;
}
function unique<T>(value: unknown, map: (row: unknown) => T, key: (row: T) => string): T[] {
  if (!Array.isArray(value) || !value.length) throw Error('Empty result');
  const rows = value.map(map);
  if (new Set(rows.map(key)).size !== rows.length) throw Error('Duplicate result');
  return rows;
}
function indicator(value: unknown): IndicatorScoringResult {
  const row = jsonObject(value);
  return {
    modelIndicatorId: jsonLong(row['modelIndicatorId']), code: jsonText(row['code']), name: jsonText(row['name']),
    unit: jsonText(row['unit']), numericValue: decimal(row['numericValue']), normalizedScore: bounded(row['normalizedScore'], 100),
  };
}
function criterion(value: unknown): CriterionScoringResult {
  const row = jsonObject(value);
  return {
    modelCriterionId: jsonLong(row['modelCriterionId']), code: jsonText(row['code']), name: jsonText(row['name']),
    score: bounded(row['score'], 100), weightUsed: bounded(row['weightUsed'], 1), weightedScore: bounded(row['weightedScore'], 100),
    indicators: unique(row['indicators'], indicator, item => item.modelIndicatorId),
  };
}
export function assessmentResultFromJson(value: unknown, id: string): AssessmentScoringResult {
  try {
    const row = jsonObject(value), assessmentId = jsonLong(row['assessmentId']);
    const completedAt = jsonText(row['completedAt']);
    if (assessmentId !== id || !isCalendarDate(completedAt.slice(0, 10)) ||
      !/^\d{4}-\d{2}-\d{2}T(?:[01]\d|2[0-3]):[0-5]\d:[0-5]\d(?:\.\d{1,9})?$/.test(completedAt)) throw Error('Invalid result');
    return { assessmentId, completedAt, totalScore: bounded(row['totalScore'], 100),
      grade: assessmentGradeFromJson(row['grade']),
      criteria: unique(row['criteria'], criterion, item => item.modelCriterionId) };
  } catch { throw Error('Dữ liệu kết quả trả về không hợp lệ. Vui lòng tải lại.'); }
}
