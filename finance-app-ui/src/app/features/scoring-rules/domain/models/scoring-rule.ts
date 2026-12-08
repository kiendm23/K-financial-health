export const MAX_RULE_VERSION = 2_147_483_647;
export const RULE_IMPLEMENTATIONS = {
  LINEAR_INTERPOLATION: 'LINEAR_INTERPOLATION_V1',
  WEIGHTED_MEAN: 'WEIGHTED_MEAN_V1',
  SINGLE_INDICATOR: 'SINGLE_INDICATOR_SCORE_V1',
} as const;
export type ScoringRuleType = keyof typeof RULE_IMPLEMENTATIONS;
export type RuleParameters =
  | { readonly weights: Readonly<Record<string, string>> }
  | { readonly indicatorCode: string }
  | null;

export interface ScoringRulePoint {
  readonly id: number;
  // Decimal text preserves the entire DECIMAL(30,10) range, without binary rounding.
  readonly inputValue: string;
  readonly scoreValue: string;
}
export interface ScoringRule {
  readonly id: number;
  readonly code: string;
  readonly version: number;
  readonly ruleType: ScoringRuleType;
  readonly implementationKey: string;
  readonly parameters: RuleParameters;
  readonly description: string | null;
  readonly points: readonly ScoringRulePoint[];
}
export interface CreateScoringRuleInput {
  readonly code: string;
  readonly version: number;
  readonly description: string | null;
  readonly ruleType: ScoringRuleType;
  readonly parameters: RuleParameters;
  readonly points: readonly { readonly inputValue: string; readonly scoreValue: string }[];
}
