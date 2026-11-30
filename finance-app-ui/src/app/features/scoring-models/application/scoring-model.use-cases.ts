import { ScoringModelError } from '../domain/errors/scoring-model-error';
import {
  ModelIndicatorInput,
  ModelVersionInput,
  ModelVersionStatus,
} from '../domain/models/scoring-model';
import { ScoringModelRepository } from '../domain/repositories/scoring-model.repository';

export function normalizeVersionInput(input: ModelVersionInput): ModelVersionInput {
  const versionCode = input.versionCode.trim();
  const name = input.name.trim();
  if (!versionCode || Array.from(versionCode).length > 30)
    throw new ScoringModelError('VALIDATION_ERROR', 'Mã phiên bản bắt buộc và tối đa 30 ký tự.');
  if (!name || Array.from(name).length > 255)
    throw new ScoringModelError('VALIDATION_ERROR', 'Tên phiên bản bắt buộc và tối đa 255 ký tự.');
  return { versionCode, name, description: input.description?.trim() ?? null };
}

export function parseCriterionWeight(raw: string): number | null {
  const text = raw.trim().replace(',', '.');
  if (!text) return null;
  const fraction = (text.split('.')[1] ?? '').replace(/0+$/, '');
  if (
    !/^(?:0?\.\d+|0|1(?:\.0+)?)$/.test(text) ||
    Number(text) <= 0 ||
    Number(text) > 1 ||
    fraction.length > 10
  ) {
    throw new ScoringModelError(
      'VALIDATION_ERROR',
      'Trọng số phải lớn hơn 0, không vượt quá 1 và tối đa 10 chữ số thập phân có nghĩa.',
    );
  }
  return Number(text);
}

/** Application operations depend on a repository port, without Angular or HTTP. */
export class ScoringModelUseCases {
  constructor(private readonly repository: ScoringModelRepository) {}

  listVersions(status: ModelVersionStatus | null = null) {
    return this.repository.listVersions(status);
  }
  getVersion(id: number) {
    return this.repository.getVersion(id);
  }
  createVersion(input: ModelVersionInput) {
    return this.repository.createVersion(normalizeVersionInput(input));
  }
  updateVersion(id: number, input: ModelVersionInput) {
    const normalized = normalizeVersionInput(input);
    // PATCH description="" clears it; null would keep the old description.
    return this.repository.updateVersion(id, {
      ...normalized,
      description: normalized.description ?? '',
    });
  }
  listCriteria(versionId: number) {
    return this.repository.listCriteria(versionId);
  }
  addCriterion(versionId: number, criterionId: number) {
    return this.repository.addCriterion(versionId, criterionId);
  }
  updateWeight(versionId: number, id: number, raw: string) {
    return this.repository.updateWeight(versionId, id, parseCriterionWeight(raw));
  }
  removeCriterion(versionId: number, id: number) {
    return this.repository.removeCriterion(versionId, id);
  }
  listIndicators(versionId: number, modelCriterionId: number) {
    return this.repository.listIndicators(versionId, modelCriterionId);
  }
  addIndicator(versionId: number, modelCriterionId: number, input: ModelIndicatorInput) {
    return this.repository.addIndicator(versionId, modelCriterionId, input);
  }
  changeFormula(versionId: number, modelCriterionId: number, id: number, formulaId: number) {
    return this.repository.changeFormula(versionId, modelCriterionId, id, formulaId);
  }
  removeIndicator(versionId: number, modelCriterionId: number, id: number) {
    return this.repository.removeIndicator(versionId, modelCriterionId, id);
  }
}
