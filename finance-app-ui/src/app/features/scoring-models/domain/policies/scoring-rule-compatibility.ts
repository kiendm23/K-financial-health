import { Indicator } from '../../../scoring-configuration/domain/models/indicator';
import { ScoringRule } from '../../../scoring-rules/domain/models/scoring-rule';

// The backend has no target indicator/unit metadata on a rule. Do not match code or thresholds.
export function isScoringRuleCompatible(
  indicator: Pick<Indicator, 'valueType'>,
  rule: ScoringRule,
): boolean {
  return (
    indicator.valueType === 'NUMERIC' &&
    rule.ruleType === 'LINEAR_INTERPOLATION' &&
    rule.implementationKey === 'LINEAR_INTERPOLATION_V1'
  );
}
