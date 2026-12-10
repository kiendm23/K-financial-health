import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_BASE_URL } from '../../../../core/config/api.config';
import { BillError, BillInput, BillQuery, BillUpdate } from '../../domain/bill';
import { BillRepository } from '../../domain/bill.repository';
import { encodeBill, readBill, readBillPage } from './bill-json';
import { transactionError } from './financial-transaction-error';

@Injectable()
export class HttpBillRepository extends BillRepository {
  private readonly http = inject(HttpClient);
  private readonly url = inject(API_BASE_URL) + '/bills';
  private readonly options = { responseType: 'text' as const, timeout: 10000 };
  override async create(input: BillInput) {
    try {
      return readBill(
        await firstValueFrom(
          this.http.post(this.url, encodeBill(input), {
            ...this.options,
            headers: { 'Content-Type': 'application/json' },
          }),
        ),
      );
    } catch (error: unknown) {
      throw transactionError(error, 'save', 'khoản phải thanh toán');
    }
  }
  override async list(query: BillQuery) {
    let params = new HttpParams()
      .set('fromDate', query.fromDate)
      .set('toDate', query.toDate)
      .set('page', query.page)
      .set('size', query.size);
    if (query.paymentStatus) params = params.set('paymentStatus', query.paymentStatus);
    try {
      return readBillPage(
        await firstValueFrom(this.http.get(this.url, { ...this.options, params })),
      );
    } catch (error: unknown) {
      throw transactionError(error, 'read', 'khoản phải thanh toán');
    }
  }
  override async getById(id: string) {
    try {
      const row = readBill(
        await firstValueFrom(this.http.get(this.url + '/' + encodeURIComponent(id), this.options)),
      );
      if (row.id !== id)
        throw new BillError('INVALID_RESPONSE', 'Khoản phải thanh toán không khớp yêu cầu.');
      return row;
    } catch (error: unknown) {
      throw transactionError(error, 'read', 'khoản phải thanh toán');
    }
  }
  override async update(id: string, input: BillUpdate) {
    try {
      const row = readBill(
        await firstValueFrom(
          this.http.patch(this.url + '/' + encodeURIComponent(id), encodeBill(input), {
            ...this.options,
            headers: { 'Content-Type': 'application/json' },
          }),
        ),
      );
      if (row.id !== id)
        throw new BillError('INVALID_RESPONSE', 'Hãy làm mới để xác nhận khoản vừa cập nhật.');
      return row;
    } catch (error: unknown) {
      throw transactionError(error, 'save', 'khoản phải thanh toán');
    }
  }
}
