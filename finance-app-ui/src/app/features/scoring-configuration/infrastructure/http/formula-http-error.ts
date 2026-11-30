import { HttpErrorResponse } from '@angular/common/http';
import { FormulaError } from '../../domain/errors/formula-error';

export function toFormulaError(error: unknown): FormulaError {
  if (error instanceof FormulaError) return error;
  if (!(error instanceof HttpErrorResponse))
    return new FormulaError('UNKNOWN_ERROR', 'Đã có lỗi xảy ra. Vui lòng thử lại.');
  const value: unknown = error.error;
  const body =
    typeof value === 'object' && value !== null
      ? (value as { code?: unknown; message?: unknown })
      : null;
  const code = typeof body?.code === 'string' ? body.code : '';
  if (error.status === 401 || ['TOKEN_MISSING', 'REFRESH_FAILED', 'UNAUTHORIZED'].includes(code)) {
    return new FormulaError(
      'SESSION_EXPIRED',
      'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.',
    );
  }
  if (error.status === 403)
    return new FormulaError('FORBIDDEN', 'Bạn không có quyền thực hiện thao tác này.');
  if (error.status === 404)
    return new FormulaError(
      'FORMULA_NOT_FOUND',
      'Công thức không còn tồn tại. Vui lòng tải lại danh sách.',
    );
  if (error.status === 409)
    return new FormulaError(
      'FORMULA_CODE_VERSION_ALREADY_EXISTS',
      'Cặp mã công thức và phiên bản đã tồn tại. Vui lòng chọn phiên bản hoặc mã khác.',
    );
  if (error.status === 0)
    return new FormulaError('NETWORK_ERROR', 'Không thể kết nối máy chủ. Vui lòng thử lại.');
  return new FormulaError(
    code || 'REQUEST_FAILED',
    error.status < 500 && typeof body?.message === 'string'
      ? body.message
      : 'Máy chủ chưa thể xử lý yêu cầu. Vui lòng thử lại sau.',
  );
}
