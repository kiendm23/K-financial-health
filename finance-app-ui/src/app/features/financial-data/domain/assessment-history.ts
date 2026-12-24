import { Assessment, AssessmentGrade, AssessmentScoringResult } from './assessment';

export interface AssessmentHistoryEntry extends Assessment {
  completedAt: string | null;
  totalScore: string | null;
  grade: AssessmentGrade | null;
}
export interface AssessmentHistoryPage {
  content: AssessmentHistoryEntry[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
export interface AssessmentComparisonRow {
  key: string;
  name: string;
  before: string | null;
  after: string | null;
  change: string | null;
}
export interface AssessmentComparison {
  before: AssessmentHistoryEntry;
  after: AssessmentHistoryEntry;
  rows: AssessmentComparisonRow[];
  beforeTotal: string;
  afterTotal: string;
  totalChange: string;
}

/** Arithmetic only: compare the values returned by the server without recalculating scores. */
export function scoreDifference(after: string, before: string): string {
  const [aw, af = ''] = after.split('.'), [bw, bf = ''] = before.split('.');
  const scale = Math.max(af.length, bf.length);
  const a = BigInt(aw + af.padEnd(scale, '0')), b = BigInt(bw + bf.padEnd(scale, '0'));
  const value = a - b, negative = value < 0n, magnitude = negative ? -value : value;
  const digits = String(magnitude).padStart(scale + 1, '0');
  return (negative ? '-' : '') + (scale ? digits.slice(0, -scale) + '.' + digits.slice(-scale) : digits);
}
export function compareAssessments(
  before: AssessmentHistoryEntry, beforeResult: AssessmentScoringResult,
  after: AssessmentHistoryEntry, afterResult: AssessmentScoringResult,
): AssessmentComparison {
  const previous = new Map(beforeResult.criteria.map(row => [row.code, row]));
  const next = new Map(afterResult.criteria.map(row => [row.code, row]));
  if (previous.size !== beforeResult.criteria.length || next.size !== afterResult.criteria.length)
    throw Error('Không thể đối chiếu các tiêu chí trùng nhau. Vui lòng tải lại.');
  const codes = [...new Set([...previous.keys(), ...next.keys()])];
  return {
    before, after, beforeTotal: beforeResult.totalScore, afterTotal: afterResult.totalScore,
    totalChange: scoreDifference(afterResult.totalScore, beforeResult.totalScore),
    rows: codes.map(code => {
      const left = previous.get(code), right = next.get(code);
      return { key: code, name: right?.name ?? left!.name,
        before: left?.weightedScore ?? null, after: right?.weightedScore ?? null,
        change: left && right ? scoreDifference(right.weightedScore, left.weightedScore) : null };
    }),
  };
}
