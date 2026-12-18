import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';
import {
  ModelCriterion,
  ModelCriterionUpdate,
  ModelIndicator,
  ModelIndicatorInput,
  ModelIndicatorUpdate,
  ModelVersion,
  ModelVersionInput,
  ModelVersionStatus,
} from '../../domain/models/scoring-model';
import { ScoringModelRepository } from '../../domain/repositories/scoring-model.repository';
import { toScoringModelError } from '../http/scoring-model-http-error';
import { readModelValidation } from '../http/model-validation-http.mapper';

@Injectable()
export class HttpScoringModelRepository extends ScoringModelRepository {
  private readonly http = inject(HttpClient);
  private readonly url = inject(API_BASE_URL) + '/scoring-model-versions';
  private readonly options = { timeout: 10_000 };
  override async validateVersion(id: number) {
    try {
      const text = await firstValueFrom(
        this.http.get(this.url + '/' + encodeURIComponent(id) + '/validation', {
          ...this.options,
          responseType: 'text',
        }),
      );
      return readModelValidation(text, id);
    } catch (error: unknown) {
      throw toScoringModelError(error);
    }
  }

  private async request<T>(operation: Promise<T>): Promise<T> {
    try {
      return await operation;
    } catch (error: unknown) {
      throw toScoringModelError(error);
    }
  }
  private modelCriteriaUrl(versionId: number, id?: number): string {
    return (
      this.url +
      '/' +
      encodeURIComponent(versionId) +
      '/model-criteria' +
      (id === undefined ? '' : '/' + encodeURIComponent(id))
    );
  }
  private modelIndicatorsUrl(versionId: number, modelCriterionId: number, id?: number): string {
    return (
      this.modelCriteriaUrl(versionId, modelCriterionId) +
      '/model-indicators' +
      (id === undefined ? '' : '/' + encodeURIComponent(id))
    );
  }
  override listVersions(status: ModelVersionStatus | null) {
    return this.request(
      firstValueFrom(
        this.http.get<readonly ModelVersion[]>(this.url, {
          ...this.options,
          params: status ? new HttpParams().set('status', status) : new HttpParams(),
        }),
      ),
    );
  }
  override getVersion(id: number) {
    return this.request(
      firstValueFrom(
        this.http.get<ModelVersion>(this.url + '/' + encodeURIComponent(id), this.options),
      ),
    );
  }
  override publishVersion(id: number) {
    return this.request(firstValueFrom(this.http.put<ModelVersion>(
      this.url + '/' + encodeURIComponent(id) + '/publication', {}, this.options,
    )));
  }
  override createVersion(input: ModelVersionInput) {
    const body = {
      versionCode: input.versionCode,
      name: input.name,
      description: input.description,
    };
    return this.request(firstValueFrom(this.http.post<ModelVersion>(this.url, body, this.options)));
  }
  override updateVersion(id: number, input: ModelVersionInput) {
    const body = {
      versionCode: input.versionCode,
      name: input.name,
      description: input.description,
    };
    return this.request(
      firstValueFrom(
        this.http.patch<ModelVersion>(this.url + '/' + encodeURIComponent(id), body, this.options),
      ),
    );
  }
  override listCriteria(versionId: number) {
    return this.request(
      firstValueFrom(
        this.http.get<readonly ModelCriterion[]>(this.modelCriteriaUrl(versionId), this.options),
      ),
    );
  }
  override addCriterion(versionId: number, criterionId: number, scoringRuleId: number | null) {
    return this.request(
      firstValueFrom(
        this.http.post<ModelCriterion>(
          this.modelCriteriaUrl(versionId),
          { criterionId, weight: null, scoringRuleId },
          this.options,
        ),
      ),
    );
  }
  override updateCriterion(versionId: number, id: number, input: ModelCriterionUpdate) {
    const body = {
      ...(input.weight !== undefined ? { weight: input.weight } : {}),
      ...(input.scoringRuleId !== undefined ? { scoringRuleId: input.scoringRuleId } : {}),
    };
    return this.request(
      firstValueFrom(
        this.http.patch<ModelCriterion>(this.modelCriteriaUrl(versionId, id), body, this.options),
      ),
    );
  }
  override removeCriterion(versionId: number, id: number) {
    return this.request(
      firstValueFrom(this.http.delete<void>(this.modelCriteriaUrl(versionId, id), this.options)),
    );
  }
  override listIndicators(versionId: number, criterionId: number) {
    return this.request(
      firstValueFrom(
        this.http.get<readonly ModelIndicator[]>(
          this.modelIndicatorsUrl(versionId, criterionId),
          this.options,
        ),
      ),
    );
  }
  override addIndicator(versionId: number, criterionId: number, input: ModelIndicatorInput) {
    return this.request(
      firstValueFrom(
        this.http.post<ModelIndicator>(
          this.modelIndicatorsUrl(versionId, criterionId),
          {
            indicatorId: input.indicatorId,
            formulaId: input.formulaId,
            scoringRuleId: input.scoringRuleId,
            formulaParameters: null,
          },
          this.options,
        ),
      ),
    );
  }
  override updateIndicator(
    versionId: number,
    criterionId: number,
    id: number,
    input: ModelIndicatorUpdate,
  ) {
    // Send only changed fields. An explicit null removes the rule; omission preserves it.
    const body = {
      ...(input.formulaId !== undefined ? { formulaId: input.formulaId } : {}),
      ...(input.scoringRuleId !== undefined ? { scoringRuleId: input.scoringRuleId } : {}),
    };
    return this.request(
      firstValueFrom(
        this.http.patch<ModelIndicator>(
          this.modelIndicatorsUrl(versionId, criterionId, id),
          body,
          this.options,
        ),
      ),
    );
  }
  override removeIndicator(versionId: number, criterionId: number, id: number) {
    return this.request(
      firstValueFrom(
        this.http.delete<void>(this.modelIndicatorsUrl(versionId, criterionId, id), this.options),
      ),
    );
  }
}
