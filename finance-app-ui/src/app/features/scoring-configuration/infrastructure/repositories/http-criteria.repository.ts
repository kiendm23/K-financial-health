import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';
import { ActivationStatus, Criterion, CreateCriterionInput } from '../../domain/models/criterion';
import { CriteriaRepository } from '../../domain/repositories/criteria.repository';
import { CriterionHttpDto } from '../http/criterion-http.dto';
import { toCriteriaError } from '../http/criteria-http-error';

function toCriterion(dto: CriterionHttpDto): Criterion {
  return {
    id: dto.id,
    code: dto.code,
    name: dto.name,
    status: dto.status,
    description: dto.description ?? null,
  };
}

@Injectable()
export class HttpCriteriaRepository extends CriteriaRepository {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);

  override async getAll(status: ActivationStatus | null = null): Promise<readonly Criterion[]> {
    try {
      const response = await firstValueFrom(
        this.http.get<CriterionHttpDto[]>(this.baseUrl + '/criteria', {
          params: status ? new HttpParams().set('status', status) : new HttpParams(),
          timeout: 10_000,
        }),
      );
      return response.map(toCriterion);
    } catch (error: unknown) {
      throw toCriteriaError(error);
    }
  }

  override async create(input: CreateCriterionInput): Promise<Criterion> {
    try {
      const response = await firstValueFrom(
        this.http.post<CriterionHttpDto>(this.baseUrl + '/criteria', input, { timeout: 10_000 }),
      );
      return toCriterion(response);
    } catch (error: unknown) {
      throw toCriteriaError(error);
    }
  }
}
