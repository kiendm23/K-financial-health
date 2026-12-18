import { ScoringModelError } from '../domain/errors/scoring-model-error';
import {
  ModelIndicatorInput,
  ModelIndicatorUpdate,
  ModelIndicator,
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

export function validateIndicatorInput(input: ModelIndicatorInput): void {
  if (
    !Number.isSafeInteger(input.indicatorId) ||
    input.indicatorId <= 0 ||
    !Number.isSafeInteger(input.formulaId) ||
    input.formulaId <= 0 ||
    (input.scoringRuleId !== null &&
      (!Number.isSafeInteger(input.scoringRuleId) || input.scoringRuleId <= 0))
  )
    throw new ScoringModelError(
      'VALIDATION_ERROR',
      'Đặc trưng, công thức và quy tắc phải có ID hợp lệ.',
    );
}

export function indicatorUpdate(
  existing: ModelIndicator,
  input: ModelIndicatorInput,
): ModelIndicatorUpdate {
  validateIndicatorInput(input);
  if (existing.indicatorId !== input.indicatorId)
    throw new ScoringModelError('VALIDATION_ERROR', 'Không thể thay đặc trưng của cấu hình đã có.');
  const update: { formulaId?: number; scoringRuleId?: number | null } = {};
  if (input.formulaId !== existing.formulaId) update.formulaId = input.formulaId;
  if (input.scoringRuleId !== existing.scoringRuleId) update.scoringRuleId = input.scoringRuleId;
  if (Object.keys(update).length === 0)
    throw new ScoringModelError('VALIDATION_ERROR', 'Chưa có thay đổi cần lưu.');
  return update;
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
  validateVersion(id: number) {
    if (!Number.isSafeInteger(id) || id <= 0)
      throw new ScoringModelError('VALIDATION_ERROR', 'ID phiên bản kiểm tra không hợp lệ.');
    return this.repository.validateVersion(id);
  }
  publishVersion(id: number) {
    return this.repository.publishVersion(id);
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
    return this.repository.addCriterion(versionId, criterionId, null);
  }
  updateWeight(versionId: number, id: number, raw: string) {
    return this.repository.updateCriterion(versionId, id, { weight: parseCriterionWeight(raw) });
  }
  updateCriterionRule(versionId: number, id: number, scoringRuleId: number | null) {
    if (scoringRuleId !== null && (!Number.isSafeInteger(scoringRuleId) || scoringRuleId <= 0))
      throw new ScoringModelError(
        'VALIDATION_ERROR',
        'ID quy tắc tiêu chí phải là số nguyên dương.',
      );
    return this.repository.updateCriterion(versionId, id, { scoringRuleId });
  }
  removeCriterion(versionId: number, id: number) {
    return this.repository.removeCriterion(versionId, id);
  }
  listIndicators(versionId: number, modelCriterionId: number) {
    return this.repository.listIndicators(versionId, modelCriterionId);
  }
  addIndicator(versionId: number, modelCriterionId: number, input: ModelIndicatorInput) {
    validateIndicatorInput(input);
    return this.repository.addIndicator(versionId, modelCriterionId, input);
  }
  updateIndicator(
    versionId: number,
    modelCriterionId: number,
    existing: ModelIndicator,
    input: ModelIndicatorInput,
  ) {
    return this.repository.updateIndicator(
      versionId,
      modelCriterionId,
      existing.id,
      indicatorUpdate(existing, input),
    );
  }
  removeIndicator(versionId: number, modelCriterionId: number, id: number) {
    return this.repository.removeIndicator(versionId, modelCriterionId, id);
  }
}
