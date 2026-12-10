import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';
import { FinancialTransactionRepository } from '../../domain/financial-transaction.repository';
import {
  TransactionInput,
  TransactionQuery,
  TransactionUpdate,
  FinancialTransactionError,
} from '../../domain/financial-transaction';
import { transactionError } from './financial-transaction-error';
import {
  encodeTransaction,
  encodeTransactionUpdate,
  readTransaction,
  readTransactionPage,
} from './financial-transaction-json';

@Injectable()
export class HttpFinancialTransactionRepository extends FinancialTransactionRepository {
  private readonly http = inject(HttpClient);
  private readonly url = inject(API_BASE_URL) + '/financial-transactions';
  private readonly options = { responseType: 'text' as const, timeout: 10000 };
  override async create(input: TransactionInput) {
    try {
      return readTransaction(
        await firstValueFrom(
          this.http.post(this.url, encodeTransaction(input), {
            ...this.options,
            headers: { 'Content-Type': 'application/json' },
          }),
        ),
      );
    } catch (error: unknown) {
      throw transactionError(error, 'save');
    }
  }
  override async list(query: TransactionQuery) {
    const params = new HttpParams()
      .set('fromDate', query.fromDate)
      .set('toDate', query.toDate)
      .set('page', query.page)
      .set('size', query.size);
    try {
      return readTransactionPage(
        await firstValueFrom(this.http.get(this.url, { ...this.options, params })),
      );
    } catch (error: unknown) {
      throw transactionError(error);
    }
  }
  override async getById(id: string) {
    try {
      const row = readTransaction(
        await firstValueFrom(this.http.get(this.url + '/' + encodeURIComponent(id), this.options)),
      );
      if (row.id !== id) throw Error('Mismatched transaction');
      return row;
    } catch (error: unknown) {
      throw transactionError(error);
    }
  }
  override async update(id: string, input: TransactionUpdate) {
    try {
      const row = readTransaction(
        await firstValueFrom(
          this.http.patch(this.url + '/' + encodeURIComponent(id), encodeTransactionUpdate(input), {
            ...this.options,
            headers: { 'Content-Type': 'application/json' },
          }),
        ),
      );
      if (row.id !== id)
        throw new FinancialTransactionError(
          'INVALID_RESPONSE',
          'Không xác nhận được giao dịch sau cập nhật. Hãy làm mới danh sách.',
        );
      return row;
    } catch (error: unknown) {
      throw transactionError(error, 'save');
    }
  }
  override async remove(id: string): Promise<void> {
    try {
      await firstValueFrom(this.http.delete(this.url + '/' + encodeURIComponent(id), this.options));
    } catch (error: unknown) {
      throw transactionError(error, 'delete');
    }
  }
}
