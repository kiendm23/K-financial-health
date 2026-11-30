import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';
import { CreateIndicatorInput, Indicator } from '../../domain/models/indicator';
import { IndicatorRepository } from '../../domain/repositories/indicator.repository';
import { CreateIndicatorHttpRequest, IndicatorHttpResponse } from '../http/indicator-http.dto';
import { toIndicatorError } from '../http/indicator-http-error';

@Injectable()
export class HttpIndicatorRepository extends IndicatorRepository {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);

  override async getByCriterion(criterionId: number): Promise<readonly Indicator[]> {
    try {
      const response = await firstValueFrom(
        this.http.get<IndicatorHttpResponse[]>(this.url(criterionId), { timeout: 10_000 }),
      );
      return response.map((item) => this.toDomain(item));
    } catch (error: unknown) {
      throw toIndicatorError(error);
    }
  }

  override async create(criterionId: number, input: CreateIndicatorInput): Promise<Indicator> {
    const body: CreateIndicatorHttpRequest = {
      code: input.code,
      name: input.name,
      unit: input.unit,
      valueType: input.valueType,
      measurementRole: input.measurementRole,
      description: input.description,
    };
    try {
      const response = await firstValueFrom(
        this.http.post<IndicatorHttpResponse>(this.url(criterionId), body, { timeout: 10_000 }),
      );
      return this.toDomain(response);
    } catch (error: unknown) {
      throw toIndicatorError(error);
    }
  }

  private url(criterionId: number): string {
    return this.baseUrl + '/criteria/' + encodeURIComponent(criterionId) + '/indicators';
  }

  private toDomain(dto: IndicatorHttpResponse): Indicator {
    return {
      id: dto.id,
      criterionId: dto.criterionId,
      code: dto.code,
      name: dto.name,
      unit: dto.unit,
      valueType: dto.valueType,
      measurementRole: dto.measurementRole,
      description: dto.description,
    };
  }
}
