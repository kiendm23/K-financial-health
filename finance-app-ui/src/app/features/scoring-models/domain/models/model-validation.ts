import { ScoringRule } from '../../../scoring-rules/domain/models/scoring-rule';
import { ModelVersionStatus } from './scoring-model';

export interface ModelConfigurationIssue {
  readonly code: string;
  readonly message: string;
  readonly path: string;
  readonly field: string;
  readonly modelCriterionId: number | null;
  readonly criterionCode: string | null;
  readonly modelIndicatorId: number | null;
  readonly indicatorCode: string | null;
  readonly expectedValue: unknown;
  readonly actualValue: unknown;
}
export interface ValidatedIndicator {
  readonly modelIndicatorId: number;
  readonly indicatorId: number;
  readonly code: string;
  readonly name: string;
  readonly unit: string;
  readonly valueType: string;
  readonly measurementRole: string;
  readonly description: string | null;
  readonly scoringRule: ScoringRule;
}
export interface ValidatedCriterion {
  readonly modelCriterionId: number;
  readonly criterionId: number;
  readonly code: string;
  readonly name: string;
  readonly status: string;
  readonly description: string | null;
  readonly weight: string;
  readonly scoringRule: ScoringRule;
  readonly indicators: readonly ValidatedIndicator[];
}
/** Read-only validation tree deliberately has no Formula fields. */
export interface ValidatedConfiguration {
  readonly id: number;
  readonly versionCode: string;
  readonly name: string;
  readonly status: ModelVersionStatus;
  readonly description: string | null;
  readonly createdAt: string;
  readonly publishedAt: string | null;
  readonly criteria: readonly ValidatedCriterion[];
}
export interface ModelValidationReport {
  readonly modelVersionId: number;
  readonly valid: boolean;
  readonly totalWeight: string;
  readonly configuration: ValidatedConfiguration | null;
  readonly errors: readonly ModelConfigurationIssue[];
}
