import {
  ModelCriterion,
  ModelCriterionUpdate,
  ModelIndicator,
  ModelIndicatorInput,
  ModelIndicatorUpdate,
  ModelVersion,
  ModelVersionInput,
  ModelVersionStatus,
} from '../models/scoring-model';
import { ModelValidationReport } from '../models/model-validation';

export abstract class ScoringModelRepository {
  abstract validateVersion(id: number): Promise<ModelValidationReport>;
  abstract listVersions(status: ModelVersionStatus | null): Promise<readonly ModelVersion[]>;
  abstract getVersion(id: number): Promise<ModelVersion>;
  abstract publishVersion(id: number): Promise<ModelVersion>;
  abstract createVersion(input: ModelVersionInput): Promise<ModelVersion>;
  abstract updateVersion(id: number, input: ModelVersionInput): Promise<ModelVersion>;
  abstract listCriteria(versionId: number): Promise<readonly ModelCriterion[]>;
  abstract addCriterion(
    versionId: number,
    criterionId: number,
    scoringRuleId: number | null,
  ): Promise<ModelCriterion>;
  abstract updateCriterion(
    versionId: number,
    id: number,
    input: ModelCriterionUpdate,
  ): Promise<ModelCriterion>;
  abstract removeCriterion(versionId: number, id: number): Promise<void>;
  abstract listIndicators(
    versionId: number,
    criterionId: number,
  ): Promise<readonly ModelIndicator[]>;
  abstract addIndicator(
    versionId: number,
    criterionId: number,
    input: ModelIndicatorInput,
  ): Promise<ModelIndicator>;
  abstract updateIndicator(
    versionId: number,
    criterionId: number,
    id: number,
    input: ModelIndicatorUpdate,
  ): Promise<ModelIndicator>;
  abstract removeIndicator(versionId: number, criterionId: number, id: number): Promise<void>;
}
