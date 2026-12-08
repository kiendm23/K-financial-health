import { HttpClient, HttpHeaders } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';
import { CreateScoringRuleInput } from '../../domain/models/scoring-rule';
import { ScoringRuleRepository } from '../../domain/repositories/scoring-rule.repository';
import { ScoringRuleHttpDto } from '../http/scoring-rule-http.dto';
import { toScoringRuleError } from '../http/scoring-rule-http-error';
import { decodeRuleJson, encodeRuleJson, toScoringRule } from '../http/scoring-rule-json';

@Injectable()
export class HttpScoringRuleRepository extends ScoringRuleRepository {
  private readonly http = inject(HttpClient);
  private readonly url = inject(API_BASE_URL) + '/scoring-rules';
  private readonly options = { responseType: 'text' as const, timeout: 10_000 };
  override async getAll() {
    try {
      const data = decodeRuleJson(await firstValueFrom(this.http.get(this.url, this.options)));
      if (!Array.isArray(data)) throw new Error('Expected scoring rule list');
      return (data as ScoringRuleHttpDto[]).map(toScoringRule);
    } catch (error: unknown) {
      throw toScoringRuleError(error);
    }
  }
  override async getById(id: number) {
    try {
      const text = await firstValueFrom(
        this.http.get(this.url + '/' + encodeURIComponent(id), this.options),
      );
      return toScoringRule(decodeRuleJson(text) as ScoringRuleHttpDto);
    } catch (error: unknown) {
      throw toScoringRuleError(error);
    }
  }
  override async create(input: CreateScoringRuleInput) {
    try {
      const text = await firstValueFrom(
        this.http.post(this.url, encodeRuleJson(input), {
          ...this.options,
          headers: new HttpHeaders({ 'Content-Type': 'application/json' }),
        }),
      );
      return toScoringRule(decodeRuleJson(text) as ScoringRuleHttpDto);
    } catch (error: unknown) {
      throw toScoringRuleError(error);
    }
  }
}
