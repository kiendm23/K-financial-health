import {
  ModelCriterion,
  ModelIndicator,
  ModelIndicatorInput,
  ModelVersion,
  ModelVersionInput,
  ModelVersionStatus,
} from '../models/scoring-model';

export abstract class ScoringModelRepository {
  abstract listVersions(status: ModelVersionStatus | null): Promise<readonly ModelVersion[]>;
  abstract getVersion(id: number): Promise<ModelVersion>;
  abstract createVersion(input: ModelVersionInput): Promise<ModelVersion>;
  abstract updateVersion(id: number, input: ModelVersionInput): Promise<ModelVersion>;
  abstract listCriteria(versionId: number): Promise<readonly ModelCriterion[]>;
  abstract addCriterion(versionId: number, criterionId: number): Promise<ModelCriterion>;
  abstract updateWeight(
    versionId: number,
    id: number,
    weight: number | null,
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
  abstract changeFormula(
    versionId: number,
    criterionId: number,
    id: number,
    formulaId: number,
  ): Promise<ModelIndicator>;
  abstract removeIndicator(versionId: number, criterionId: number, id: number): Promise<void>;
}
