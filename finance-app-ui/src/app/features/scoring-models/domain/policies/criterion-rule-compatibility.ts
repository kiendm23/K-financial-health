import { ScoringRule } from '../../../scoring-rules/domain/models/scoring-rule';

/** Matches CriterionScoringRulePolicy; never infers a relation from the rule's code/ID. */
export function isCriterionRuleCompatible(criterionCode: string, rule: ScoringRule): boolean {
  const code = criterionCode.trim().toUpperCase();
  const parameters = rule.parameters;
  if (code === 'C1') {
    return (
      rule.ruleType === 'WEIGHTED_MEAN' &&
      rule.implementationKey === 'WEIGHTED_MEAN_V1' &&
      parameters !== null &&
      'weights' in parameters &&
      Object.keys(parameters.weights).length === 2 &&
      parameters.weights['SR'] === '0.5' &&
      parameters.weights['DR'] === '0.5'
    );
  }
  const sources: Readonly<Record<string, string>> = { C2: 'RM', C3: 'OTR', C4: 'CVI' };
  return (
    !!sources[code] &&
    rule.ruleType === 'SINGLE_INDICATOR' &&
    rule.implementationKey === 'SINGLE_INDICATOR_SCORE_V1' &&
    parameters !== null &&
    'indicatorCode' in parameters &&
    parameters.indicatorCode === sources[code]
  );
}
