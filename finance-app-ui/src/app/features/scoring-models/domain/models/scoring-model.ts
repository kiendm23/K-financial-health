import { ActivationStatus } from '../../../scoring-configuration/domain/models/criterion';
import { JsonObject } from '../../../scoring-configuration/domain/models/formula';
import {
  IndicatorValueType,
  MeasurementRole,
} from '../../../scoring-configuration/domain/models/indicator';

export type ModelVersionStatus = 'DRAFT' | 'PUBLISHED' | 'RETIRED';

export interface ModelVersion {
  readonly id: number;
  readonly versionCode: string;
  readonly name: string;
  readonly status: ModelVersionStatus;
  readonly description: string | null;
  readonly createdAt: string;
  readonly publishedAt: string | null;
}

export interface ModelVersionInput {
  readonly versionCode: string;
  readonly name: string;
  readonly description: string | null;
}

export interface ModelCriterion {
  readonly id: number;
  readonly modelVersionId: number;
  readonly criterionId: number;
  readonly criterionCode: string;
  readonly criterionName: string;
  readonly criterionStatus: ActivationStatus;
  readonly weight: number | null;
  readonly scoringRuleId: number | null;
}
export interface ModelCriterionUpdate {
  readonly weight?: number | null;
  readonly scoringRuleId?: number | null;
}

export interface ModelIndicator {
  readonly id: number;
  readonly modelVersionId: number;
  readonly modelCriterionId: number;
  readonly criterionId: number;
  readonly indicatorId: number;
  readonly indicatorCode: string;
  readonly indicatorName: string;
  readonly unit: string;
  readonly valueType: IndicatorValueType;
  readonly measurementRole: MeasurementRole;
  readonly formulaId: number;
  readonly formulaCode: string;
  readonly formulaVersion: number;
  readonly formulaImplementationKey: string;
  readonly formulaExpression: string;
  readonly scoringRuleId: number | null;
  readonly formulaParameters: JsonObject | null;
}

export interface ModelIndicatorInput {
  readonly indicatorId: number;
  readonly formulaId: number;
  readonly scoringRuleId: number | null;
}

export interface ModelIndicatorUpdate {
  readonly formulaId?: number;
  readonly scoringRuleId?: number | null;
}
