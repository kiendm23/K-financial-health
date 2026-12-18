import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';
import { Assessment, AssessmentInputs, AssessmentMonth, AssessmentPage, AssessmentRepository } from '../../domain/assessment';
import { moneyDecimal, moneyMinor } from '../../domain/money';
import { decodeFinancialJson, jsonLong } from './financial-transaction-json';

export function assessmentFailure(error: unknown): { code?: string; message?: string; errors?: { message: string }[] } {
  if (!(error instanceof HttpErrorResponse)) return {};
  try { return typeof error.error === 'string' ? JSON.parse(error.error) : error.error ?? {}; }
  catch { return {}; }
}
@Injectable()
export class HttpAssessmentRepository extends AssessmentRepository {
  private readonly http = inject(HttpClient);
  private readonly url = inject(API_BASE_URL) + '/financial-assessments';
  private async request<T>(method: string, path: string, body?: unknown): Promise<T> {
    const raw = await firstValueFrom(this.http.request(method, this.url + path, {
      body, withCredentials: true, responseType: 'text', timeout: 20000,
      headers: body === undefined ? undefined : new HttpHeaders({ 'Content-Type': 'application/json' }),
    }));
    return (raw ? decodeFinancialJson(raw) : undefined) as T;
  }
  private id(id: string): string { return jsonLong(id); }
  private number(value: string): string {
    const minor = moneyMinor(value);
    if (minor === null) throw Error('Số tiền không hợp lệ.');
    return moneyDecimal(minor);
  }
  list(page: number) { return this.request<AssessmentPage>('GET', '?page=' + page); }
  async inputs(id: string): Promise<AssessmentInputs> {
    const path = '/' + this.id(id);
    try { return await this.request<AssessmentInputs>('GET', path + '/inputs'); }
    catch (error) {
      if (!['INPUTS_CAPTURED', 'ASSESSMENT_NOT_EDITABLE'].includes(assessmentFailure(error).code ?? '')) throw error;
      return this.request<AssessmentInputs>('GET', path + '/input-snapshot');
    }
  }
  create(start: string, end: string) { return this.request<Assessment>('POST', '', { periodStart: start, periodEnd: end }); }
  async saveReserve(id: string, amount: string, date: string): Promise<void> {
    await this.request('PUT', '/' + this.id(id) + '/reserve',
      '{"availableReserveAmount":' + this.number(amount) + ',"balanceAsOfDate":' + JSON.stringify(date) + '}');
  }
  async confirmMonth(id: string, month: AssessmentMonth): Promise<void> {
    const body = month.confirmed ? '{"confirmed":false}' : '{"confirmed":true,"incomeAmount":' +
      this.number(month.incomeAmount) + ',"expenseAmount":' + this.number(month.expenseAmount) +
      ',"essentialExpenseAmount":' + (month.essentialExpenseAmount === null ? 'null' : this.number(month.essentialExpenseAmount)) + '}';
    await this.request('PUT', '/' + this.id(id) + '/monthly-inputs/' + encodeURIComponent(month.monthStart), body);
  }
  capture(id: string, revision: string) {
    return this.request<AssessmentInputs>('PUT', '/' + this.id(id) + '/input-snapshot',
      { inputRevision: revision, confirmBillsComplete: true });
  }
}
