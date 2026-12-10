import { HttpErrorResponse } from '@angular/common/http';
import { FinancialTransactionError } from '../../domain/financial-transaction';

export function transactionError(
  error: unknown,
  operation: 'read' | 'save' | 'delete' = 'read',
  resource = 'giao dịch',
): FinancialTransactionError {
  if (error instanceof FinancialTransactionError) return error;
  if (
    (error instanceof Error && error.name === 'TimeoutError') ||
    (error instanceof HttpErrorResponse && error.status === 0)
  )
    return new FinancialTransactionError(
      'NETWORK_ERROR',
      operation !== 'read'
        ? `Chưa xác nhận được kết quả ${operation === 'delete' ? 'xóa' : 'lưu'}. Hãy làm mới danh sách để kiểm tra trước khi gửi lại.`
        : `Không tải được ${resource}. Kiểm tra kết nối và thử lại.`,
    );
  if (!(error instanceof HttpErrorResponse))
    return new FinancialTransactionError(
      'UNKNOWN_ERROR',
      `Không xử lý được yêu cầu ${resource}. Vui lòng thử lại.`,
    );
  let body: unknown = error.error;
  if (typeof body === 'string') {
    try {
      body = JSON.parse(body);
    } catch {
      body = null;
    }
  }
  const api =
    body && typeof body === 'object' ? (body as { code?: unknown; message?: unknown }) : null;
  if (
    error.status === 401 ||
    ['REFRESH_FAILED', 'TOKEN_MISSING', 'UNAUTHORIZED'].includes(String(api?.code))
  )
    return new FinancialTransactionError(
      'SESSION_EXPIRED',
      'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.',
    );
  if (error.status === 403)
    return new FinancialTransactionError('FORBIDDEN', 'Bạn không có quyền thực hiện yêu cầu này.');
  if (error.status === 404)
    return new FinancialTransactionError(
      resource === 'giao dịch' ? 'FINANCIAL_TRANSACTION_NOT_FOUND' : 'BILL_NOT_FOUND',
      resource === 'giao dịch'
        ? 'Giao dịch không tồn tại hoặc không thuộc tài khoản của bạn.'
        : 'Khoản phải thanh toán không tồn tại hoặc không thuộc tài khoản của bạn.',
    );
  return new FinancialTransactionError(
    typeof api?.code === 'string' ? api.code : 'REQUEST_FAILED',
    error.status < 500 && typeof api?.message === 'string'
      ? api.message
      : operation !== 'read'
        ? `Chưa xác nhận được kết quả ${operation === 'delete' ? 'xóa' : 'lưu'}. Hãy làm mới danh sách trước khi gửi lại.`
        : `Máy chủ chưa thể tải ${resource}. Vui lòng thử lại.`,
  );
}
