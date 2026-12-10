import { Bill, BillError, BillInput, BillPage, BillUpdate } from '../../domain/bill';
import { isCalendarDate, PaymentStatus } from '../../domain/financial-entry';
import { moneyDecimal, moneyMinor } from '../../domain/money';
import {
  decodeFinancialJson,
  jsonObject,
  jsonText,
  jsonLong,
  jsonCount,
} from './financial-transaction-json';

function bill(value: unknown): Bill {
  const row = jsonObject(value),
    amount = moneyMinor(jsonText(row['amountDue'])),
    dueDate = jsonText(row['dueDate']),
    status = jsonText(row['paymentStatus']);
  const paid = row['fullyPaidAt'] === null ? null : jsonText(row['fullyPaidAt']);
  if (
    amount === null ||
    amount <= 0n ||
    !isCalendarDate(dueDate) ||
    !['UNKNOWN', 'NOT_FULLY_PAID', 'FULLY_PAID'].includes(status) ||
    (paid !== null && (!isCalendarDate(paid) || status !== 'FULLY_PAID'))
  )
    throw Error('Invalid bill');
  return {
    id: jsonLong(row['id']),
    userId: jsonLong(row['userId']),
    importJobId: row['importJobId'] === null ? null : jsonLong(row['importJobId']),
    billName: jsonText(row['billName']),
    amountDue: moneyDecimal(amount),
    dueDate,
    paymentStatus: status as PaymentStatus,
    fullyPaidAt: paid,
    source: jsonText(row['source']),
    createdAt: jsonText(row['createdAt']),
    updatedAt: jsonText(row['updatedAt']),
  };
}
function invalid(): BillError {
  return new BillError(
    'INVALID_RESPONSE',
    'Không đọc được khoản phải thanh toán từ máy chủ. Vui lòng thử lại.',
  );
}
export function readBill(raw: string): Bill {
  try {
    return bill(decodeFinancialJson(raw));
  } catch {
    throw invalid();
  }
}
export function readBillPage(raw: string): BillPage {
  try {
    const row = jsonObject(decodeFinancialJson(raw));
    if (!Array.isArray(row['items'])) throw Error('Missing items');
    return {
      items: row['items'].map(bill),
      page: jsonCount(row['page']),
      size: jsonCount(row['size']),
      totalElements: jsonCount(row['totalElements']),
      totalPages: jsonCount(row['totalPages']),
    };
  } catch {
    throw invalid();
  }
}
export function encodeBill(input: BillInput | BillUpdate): string {
  const metadata: Record<string, unknown> = {};
  for (const key of ['billName', 'dueDate', 'paymentStatus', 'fullyPaidAt'] as const)
    if (Object.hasOwn(input, key)) metadata[key] = input[key];
  const text = JSON.stringify(metadata);
  if (!Object.hasOwn(input, 'amountDue')) return text;
  const amount = typeof input.amountDue === 'string' ? moneyMinor(input.amountDue) : null;
  if (amount === null || amount <= 0n)
    throw new BillError('VALIDATION_ERROR', 'Số tiền phải thanh toán không hợp lệ.');
  return (
    text.slice(0, -1) +
    (Object.keys(metadata).length ? ',' : '') +
    '"amountDue":' +
    moneyDecimal(amount) +
    '}'
  );
}
