import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';
import { CreateFormulaInput, Formula } from '../../domain/models/formula';
import { FormulaRepository } from '../../domain/repositories/formula.repository';
import { CreateFormulaHttpDto, FormulaHttpDto } from '../http/formula-http.dto';
import { toFormulaError } from '../http/formula-http-error';

function toFormula(dto: FormulaHttpDto): Formula {
  return {
    id: dto.id,
    code: dto.code,
    version: dto.version,
    expression: dto.expression,
    implementationKey: dto.implementationKey,
    inputSchema: dto.inputSchema,
    description: dto.description ?? null,
  };
}
@Injectable()
export class HttpFormulaRepository extends FormulaRepository {
  private readonly http = inject(HttpClient);
  private readonly url = inject(API_BASE_URL) + '/formulas';

  override async getAll(code: string | null = null): Promise<readonly Formula[]> {
    try {
      const response = await firstValueFrom(
        this.http.get<FormulaHttpDto[]>(this.url, {
          params: code === null ? new HttpParams() : new HttpParams().set('code', code),
          timeout: 10_000,
        }),
      );
      return response.map(toFormula);
    } catch (error: unknown) {
      throw toFormulaError(error);
    }
  }
  override async getById(id: number): Promise<Formula> {
    try {
      return toFormula(
        await firstValueFrom(
          this.http.get<FormulaHttpDto>(this.url + '/' + encodeURIComponent(id), {
            timeout: 10_000,
          }),
        ),
      );
    } catch (error: unknown) {
      throw toFormulaError(error);
    }
  }
  override async create(input: CreateFormulaInput): Promise<Formula> {
    const body: CreateFormulaHttpDto = {
      code: input.code,
      version: input.version,
      expression: input.expression,
      implementationKey: input.implementationKey,
      inputSchema: input.inputSchema,
      description: input.description,
    };
    try {
      return toFormula(
        await firstValueFrom(this.http.post<FormulaHttpDto>(this.url, body, { timeout: 10_000 })),
      );
    } catch (error: unknown) {
      throw toFormulaError(error);
    }
  }
}
