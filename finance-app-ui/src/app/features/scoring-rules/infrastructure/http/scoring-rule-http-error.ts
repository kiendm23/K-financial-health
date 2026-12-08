import { HttpErrorResponse } from '@angular/common/http';
import { ScoringRuleError } from '../../domain/errors/scoring-rule-error';

export function toScoringRuleError(error: unknown): ScoringRuleError {
  if (error instanceof ScoringRuleError) return error;
  if (error instanceof Error && error.name === 'TimeoutError')
    return new ScoringRuleError('NETWORK_ERROR', 'Máy chủ phản hồi quá chậm. Vui lòng thử lại.');
  if (!(error instanceof HttpErrorResponse))
    return new ScoringRuleError('UNKNOWN_ERROR', 'Đã có lỗi xảy ra. Vui lòng thử lại.');
  let body: unknown = error.error;
  if (typeof body === 'string') {
    try {
      body = JSON.parse(body) as unknown;
    } catch {
      body = null;
    }
  }
  const api =
    typeof body === 'object' && body !== null
      ? (body as { code?: unknown; message?: unknown })
      : null;
  const code = typeof api?.code === 'string' ? api.code : '';
  if (error.status === 401 || ['TOKEN_MISSING', 'REFRESH_FAILED', 'UNAUTHORIZED'].includes(code))
    return new ScoringRuleError(
      'SESSION_EXPIRED',
      'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.',
    );
  if (error.status === 403)
    return new ScoringRuleError('FORBIDDEN', 'Bạn không có quyền quản lý quy tắc chấm điểm.');
  if (error.status === 404)
    return new ScoringRuleError(
      'SCORING_RULE_NOT_FOUND',
      'Quy tắc không còn tồn tại. Vui lòng tải lại danh sách.',
    );
  if (code === 'SCORING_RULE_CODE_VERSION_ALREADY_EXISTS')
    return new ScoringRuleError(
      code,
      'Mã và phiên bản quy tắc đã tồn tại. Vui lòng chọn phiên bản hoặc mã khác.',
    );
  if (code === 'RESOURCE_CONFLICT')
    return new ScoringRuleError(code, 'Dữ liệu đang có xung đột. Vui lòng làm mới và thử lại.');
  if (error.status === 0)
    return new ScoringRuleError('NETWORK_ERROR', 'Không thể kết nối máy chủ. Vui lòng thử lại.');
  return new ScoringRuleError(
    code || 'REQUEST_FAILED',
    error.status < 500 && typeof api?.message === 'string'
      ? api.message
      : 'Máy chủ chưa thể xử lý yêu cầu. Vui lòng thử lại sau.',
  );
}
