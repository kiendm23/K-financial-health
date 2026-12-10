import { isCalendarDate } from '../../domain/financial-entry';
import {
  FinancialTransaction,
  FinancialTransactionError,
  TransactionInput,
  TransactionPage,
  TransactionType,
  TransactionUpdate,
} from '../../domain/financial-transaction';
import { moneyDecimal, moneyMinor } from '../../domain/money';

function decode(text: string): unknown {
  return JSON.parse(
    text.replace(
      /("(?:[^"\\]|\\.)*")|(-?(?:0|[1-9]\d*)(?:\.\d+)?(?:[eE][+-]?\d+)?)/g,
      (token: string, quoted: string | undefined) => (quoted ? token : JSON.stringify(token)),
    ),
  ) as unknown;
}
function object(value: unknown): Record<string, unknown> {
  if (!value || typeof value !== 'object' || Array.isArray(value)) throw Error('Expected object');
  return value as Record<string, unknown>;
}
function text(value: unknown): string {
  if (typeof value !== 'string') throw Error('Expected text');
  return value;
}
function long(value: unknown): string {
  const raw = text(value);
  if (!/^[1-9]\d*$/.test(raw) || BigInt(raw) > 9223372036854775807n) throw Error('Invalid Long');
  return raw;
}
function count(value: unknown): number {
  const raw = text(value),
    number = Number(raw);
  if (!/^\d+$/.test(raw) || !Number.isSafeInteger(number) || number < 0)
    throw Error('Invalid count');
  return number;
}
export {
  decode as decodeFinancialJson,
  object as jsonObject,
  text as jsonText,
  long as jsonLong,
  count as jsonCount,
};
function transaction(value: unknown): FinancialTransaction {
  const row = object(value),
    transactionType = text(row['transactionType']),
    date = text(row['transactionDate']);
  const amount = moneyMinor(text(row['amount'])),
    essential = row['isEssential'];
  if (
    !['INCOME', 'EXPENSE', 'INTERNAL_TRANSFER'].includes(transactionType) ||
    !isCalendarDate(date) ||
    amount === null ||
    amount <= 0n ||
    (essential !== null && typeof essential !== 'boolean') ||
    (transactionType !== 'EXPENSE' && essential !== null)
  )
    throw Error('Invalid transaction');
  return {
    id: long(row['id']),
    userId: long(row['userId']),
    importJobId: row['importJobId'] === null ? null : long(row['importJobId']),
    transactionDate: date,
    transactionType: transactionType as TransactionType,
    amount: moneyDecimal(amount),
    isEssential: essential as boolean | null,
    source: text(row['source']),
    description: row['description'] === null ? null : text(row['description']),
    createdAt: text(row['createdAt']),
    updatedAt: text(row['updatedAt']),
  };
}
function invalid(): FinancialTransactionError {
  return new FinancialTransactionError(
    'INVALID_RESPONSE',
    'Không đọc được dữ liệu giao dịch từ máy chủ. Vui lòng thử lại.',
  );
}
export function readTransaction(raw: string): FinancialTransaction {
  try {
    return transaction(decode(raw));
  } catch {
    throw invalid();
  }
}
export function readTransactionPage(raw: string): TransactionPage {
  try {
    const dto = object(decode(raw));
    if (!Array.isArray(dto['items'])) throw Error('Missing items');
    return {
      items: dto['items'].map(transaction),
      page: count(dto['page']),
      size: count(dto['size']),
      totalElements: count(dto['totalElements']),
      totalPages: count(dto['totalPages']),
    };
  } catch {
    throw invalid();
  }
}
export function encodeTransaction(input: TransactionInput): string {
  const amount = moneyMinor(input.amount);
  if (amount === null || amount <= 0n)
    throw new FinancialTransactionError('VALIDATION_ERROR', 'Số tiền không hợp lệ.');
  const metadata = JSON.stringify({
    transactionDate: input.transactionDate,
    transactionType: input.transactionType,
    isEssential: input.isEssential,
    description: input.description,
  });
  return metadata.slice(0, -1) + ',"amount":' + moneyDecimal(amount) + '}';
}
export function encodeTransactionUpdate(input: TransactionUpdate): string {
  const metadata: Record<string, unknown> = {};
  for (const key of ['transactionDate', 'transactionType', 'isEssential', 'description'] as const) {
    if (Object.hasOwn(input, key)) metadata[key] = input[key];
  }
  const json = JSON.stringify(metadata);
  if (!Object.hasOwn(input, 'amount')) return json;
  const amount = typeof input.amount === 'string' ? moneyMinor(input.amount) : null;
  if (amount === null || amount <= 0n)
    throw new FinancialTransactionError('VALIDATION_ERROR', 'Số tiền không hợp lệ.');
  return (
    json.slice(0, -1) +
    (Object.keys(metadata).length ? ',' : '') +
    '"amount":' +
    moneyDecimal(amount) +
    '}'
  );
}
