import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';
import {
  ModelCriterion,
  ModelIndicator,
  ModelIndicatorInput,
  ModelVersion,
  ModelVersionInput,
  ModelVersionStatus,
} from '../../domain/models/scoring-model';
import { ScoringModelRepository } from '../../domain/repositories/scoring-model.repository';
import { toScoringModelError } from '../http/scoring-model-http-error';

@Injectable()
export class HttpScoringModelRepository extends ScoringModelRepository {
  private readonly http = inject(HttpClient);
  private readonly url = inject(API_BASE_URL) + '/scoring-model-versions';
  private readonly options = { timeout: 10_000 };

  private async request<T>(operation: Promise<T>): Promise<T> {
    try {
      return await operation;
    } catch (error: unknown) {
      throw toScoringModelError(error);
    }
  }
  private criteriaUrl(versionId: number, id?: number): string {
    return (
      this.url +
      '/' +
      encodeURIComponent(versionId) +
      '/criteria' +
      (id === undefined ? '' : '/' + encodeURIComponent(id))
    );
  }
  private indicatorsUrl(versionId: number, criterionId: number, id?: number): string {
    return (
      this.criteriaUrl(versionId, criterionId) +
      '/indicators' +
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
        this.http.get<readonly ModelCriterion[]>(this.criteriaUrl(versionId), this.options),
      ),
    );
  }
  override addCriterion(versionId: number, criterionId: number) {
    return this.request(
      firstValueFrom(
        this.http.post<ModelCriterion>(
          this.criteriaUrl(versionId),
          { criterionId, weight: null },
          this.options,
        ),
      ),
    );
  }
  override updateWeight(versionId: number, id: number, weight: number | null) {
    return this.request(
      firstValueFrom(
        this.http.patch<ModelCriterion>(this.criteriaUrl(versionId, id), { weight }, this.options),
      ),
    );
  }
  override removeCriterion(versionId: number, id: number) {
    return this.request(
      firstValueFrom(this.http.delete<void>(this.criteriaUrl(versionId, id), this.options)),
    );
  }
  override listIndicators(versionId: number, criterionId: number) {
    return this.request(
      firstValueFrom(
        this.http.get<readonly ModelIndicator[]>(
          this.indicatorsUrl(versionId, criterionId),
          this.options,
        ),
      ),
    );
  }
  override addIndicator(versionId: number, criterionId: number, input: ModelIndicatorInput) {
    return this.request(
      firstValueFrom(
        this.http.post<ModelIndicator>(
          this.indicatorsUrl(versionId, criterionId),
          {
            indicatorId: input.indicatorId,
            formulaId: input.formulaId,
            formulaParameters: null,
          },
          this.options,
        ),
      ),
    );
  }
  override changeFormula(versionId: number, criterionId: number, id: number, formulaId: number) {
    // Omit formulaParameters to preserve the existing configuration.
    return this.request(
      firstValueFrom(
        this.http.patch<ModelIndicator>(
          this.indicatorsUrl(versionId, criterionId, id),
          { formulaId },
          this.options,
        ),
      ),
    );
  }
  override removeIndicator(versionId: number, criterionId: number, id: number) {
    return this.request(
      firstValueFrom(
        this.http.delete<void>(this.indicatorsUrl(versionId, criterionId, id), this.options),
      ),
    );
  }
}
