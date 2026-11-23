import { HttpErrorResponse } from '@angular/common/http';
import { CriteriaError } from '../../domain/errors/criteria-error';

export function toCriteriaError(error: unknown): CriteriaError {
  if (error instanceof CriteriaError) {
    return error;
  }
  if (!(error instanceof HttpErrorResponse)) {
    return new CriteriaError('UNKNOWN_ERROR', 'Đã có lỗi xảy ra. Vui lòng thử lại.');
  }
  const body: unknown = error.error;
  const payload =
    typeof body === 'object' && body !== null
      ? (body as { code?: unknown; message?: unknown })
      : null;
  const code = typeof payload?.code === 'string' ? payload.code : '';

  if (error.status === 401 || ['TOKEN_MISSING', 'REFRESH_FAILED', 'UNAUTHORIZED'].includes(code)) {
    return new CriteriaError(
      'SESSION_EXPIRED',
      'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.',
    );
  }
  if (error.status === 403) {
    return new CriteriaError('FORBIDDEN', 'Bạn không có quyền thực hiện thao tác này.');
  }
  if (error.status === 0) {
    return new CriteriaError('NETWORK_ERROR', 'Không thể kết nối máy chủ. Vui lòng thử lại.');
  }
  if (error.status === 409) {
    return new CriteriaError('CONFLICT', 'Mã tiêu chí đã tồn tại hoặc dữ liệu bị trùng.');
  }
  return new CriteriaError(
    code || 'REQUEST_FAILED',
    error.status < 500 && typeof payload?.message === 'string'
      ? payload.message
      : 'Máy chủ chưa thể xử lý yêu cầu. Vui lòng thử lại sau.',
  );
}
