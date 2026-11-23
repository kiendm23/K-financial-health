import { HttpErrorResponse } from '@angular/common/http';
import { AuthError } from '../../domain/errors/auth-error';

export function toAuthError(error: unknown): AuthError {
  if (error instanceof AuthError) {
    return error;
  }
  if (!(error instanceof HttpErrorResponse)) {
    return new AuthError('UNKNOWN_ERROR', 'Đã có lỗi xảy ra. Vui lòng thử lại.');
  }
  if (error.status === 0) {
    return new AuthError('NETWORK_ERROR', 'Không thể kết nối máy chủ. Vui lòng thử lại.');
  }

  const body: unknown = error.error;
  const apiError =
    typeof body === 'object' && body !== null
      ? (body as { code?: unknown; message?: unknown })
      : null;
  const fallbackCode =
    error.status === 401 ? 'UNAUTHORIZED' : error.status === 403 ? 'FORBIDDEN' : 'HTTP_ERROR';

  return new AuthError(
    typeof apiError?.code === 'string' ? apiError.code : fallbackCode,
    error.status < 500 && typeof apiError?.message === 'string'
      ? apiError.message
      : 'Máy chủ chưa thể xử lý yêu cầu. Vui lòng thử lại sau.',
  );
}
