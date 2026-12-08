import { HttpErrorResponse } from '@angular/common/http';
import { ScoringModelError } from '../../domain/errors/scoring-model-error';

const messages: Readonly<Record<string, string>> = {
  SCORING_MODEL_VERSION_CODE_ALREADY_EXISTS: 'Mã phiên bản đã tồn tại. Vui lòng chọn mã khác.',
  SCORING_MODEL_VERSION_NOT_EDITABLE:
    'Phiên bản không còn ở trạng thái nháp. Hãy làm mới để xem cấu hình hiện tại.',
  SCORING_MODEL_VERSION_NOT_FOUND: 'Phiên bản không còn tồn tại.',
  MODEL_CRITERION_NOT_FOUND: 'Cấu hình tiêu chí không còn tồn tại. Vui lòng làm mới.',
  MODEL_CRITERION_ALREADY_EXISTS: 'Tiêu chí đã được chọn trong phiên bản này.',
  MODEL_CRITERION_HAS_INDICATORS:
    'Hãy gỡ các cấu hình đặc trưng trước khi gỡ tiêu chí khỏi phiên bản.',
  MODEL_INDICATOR_NOT_FOUND: 'Cấu hình đặc trưng không còn tồn tại. Vui lòng làm mới.',
  MODEL_INDICATOR_ALREADY_EXISTS: 'Đặc trưng đã được chọn trong tiêu chí này.',
  MODEL_INDICATOR_HAS_RESULTS:
    'Không thể gỡ cấu hình đặc trưng đang có kết quả đánh giá tham chiếu.',
  CRITERION_INACTIVE: 'Tiêu chí đã ngừng hoạt động. Không thể thêm cấu hình mới vào tiêu chí này.',
  CRITERION_NOT_FOUND: 'Tiêu chí không còn tồn tại. Vui lòng làm mới.',
  INDICATOR_NOT_FOUND: 'Đặc trưng không còn thuộc tiêu chí này. Vui lòng làm mới.',
  FORMULA_NOT_FOUND: 'Công thức không còn tồn tại. Vui lòng chọn lại.',
  SCORING_RULE_NOT_FOUND:
    'Quy tắc chấm điểm không còn tồn tại. Hãy tải lại danh sách quy tắc rồi chọn lại hoặc gỡ rule hiện tại.',
  RESOURCE_CONFLICT: 'Dữ liệu đang có liên kết hoặc đã thay đổi. Vui lòng làm mới.',
};

export function toScoringModelError(error: unknown): ScoringModelError {
  if (error instanceof ScoringModelError) return error;
  if (error instanceof Error && error.name === 'TimeoutError')
    return new ScoringModelError('NETWORK_ERROR', 'Máy chủ phản hồi quá chậm. Vui lòng thử lại.');
  if (!(error instanceof HttpErrorResponse))
    return new ScoringModelError('UNKNOWN_ERROR', 'Đã có lỗi xảy ra. Vui lòng thử lại.');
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
  const code = typeof api?.code === 'string' ? api.code : 'REQUEST_FAILED';
  if (error.status === 401 || ['TOKEN_MISSING', 'REFRESH_FAILED', 'UNAUTHORIZED'].includes(code))
    return new ScoringModelError(
      'SESSION_EXPIRED',
      'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.',
    );
  if (error.status === 403)
    return new ScoringModelError('FORBIDDEN', 'Bạn không có quyền truy cập cấu hình phiên bản.');
  if (error.status === 0)
    return new ScoringModelError('NETWORK_ERROR', 'Không thể kết nối máy chủ. Vui lòng thử lại.');
  return new ScoringModelError(
    code,
    messages[code] ??
      (error.status < 500 && typeof api?.message === 'string'
        ? api.message
        : 'Máy chủ chưa thể xử lý yêu cầu. Vui lòng thử lại sau.'),
  );
}
