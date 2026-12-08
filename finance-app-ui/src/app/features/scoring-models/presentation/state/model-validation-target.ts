import { ModelConfigurationIssue } from '../../domain/models/model-validation';
import { ModelCriterion } from '../../domain/models/scoring-model';

export interface ModelValidationTarget {
  readonly kind:
    'addCriterion' | 'addIndicator' | 'indicator' | 'criterion' | 'weights' | 'version';
  readonly criterionId: number | null;
  readonly indicatorId: number | null;
}
export function modelValidationTarget(
  issue: ModelConfigurationIssue,
  criteria: readonly ModelCriterion[],
): ModelValidationTarget | null {
  if (issue.code === 'MISSING_CRITERION')
    return { kind: 'addCriterion', criterionId: null, indicatorId: null };
  if (issue.modelCriterionId !== null) {
    const criterion = criteria.find((row) => row.id === issue.modelCriterionId);
    if (!criterion) return null;
    if (issue.code === 'MISSING_INDICATOR')
      return { kind: 'addIndicator', criterionId: criterion.id, indicatorId: null };
    return {
      kind: issue.modelIndicatorId !== null ? 'indicator' : 'criterion',
      criterionId: criterion.id,
      indicatorId: issue.modelIndicatorId,
    };
  }
  if (issue.field === 'totalWeight')
    return { kind: 'weights', criterionId: criteria[0]?.id ?? null, indicatorId: null };
  if (issue.criterionCode === null && issue.indicatorCode === null)
    return { kind: 'version', criterionId: null, indicatorId: null };
  return null;
}
