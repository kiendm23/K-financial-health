import { HttpErrorResponse } from '@angular/common/http';
import { IndicatorError } from '../../domain/errors/indicator-error';

export function toIndicatorError(error: unknown): IndicatorError {
  if (error instanceof IndicatorError) return error;
  if (!(error instanceof HttpErrorResponse)) {
    return new IndicatorError('UNKNOWN_ERROR', 'Đã có lỗi xảy ra. Vui lòng thử lại.');
  }
  const body: unknown = error.error;
  const payload =
    typeof body === 'object' && body !== null
      ? (body as { code?: unknown; message?: unknown })
      : null;
  const code = typeof payload?.code === 'string' ? payload.code : '';
  if (error.status === 401 || ['TOKEN_MISSING', 'REFRESH_FAILED', 'UNAUTHORIZED'].includes(code)) {
    return new IndicatorError(
      'SESSION_EXPIRED',
      'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.',
    );
  }
  if (error.status === 403)
    return new IndicatorError('FORBIDDEN', 'Bạn không có quyền thực hiện thao tác này.');
  if (error.status === 0)
    return new IndicatorError('NETWORK_ERROR', 'Không thể kết nối máy chủ. Vui lòng thử lại.');
  if (error.status === 404)
    return new IndicatorError(
      'CRITERION_NOT_FOUND',
      'Tiêu chí không còn tồn tại. Vui lòng tải lại danh sách tiêu chí.',
    );
  if (error.status === 409)
    return new IndicatorError(
      'INDICATOR_CODE_ALREADY_EXISTS',
      'Mã đặc trưng đã tồn tại trong tiêu chí đang chọn. Vui lòng chọn mã khác.',
    );
  return new IndicatorError(
    code || 'REQUEST_FAILED',
    error.status < 500 && typeof payload?.message === 'string'
      ? payload.message
      : 'Máy chủ chưa thể xử lý yêu cầu. Vui lòng thử lại sau.',
  );
}
