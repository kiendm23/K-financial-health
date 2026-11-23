import { AuthError } from '../../domain/errors/auth-error';

const messages: Readonly<Record<string, string>> = {
  BAD_CREDENTIALS: 'Email, số điện thoại hoặc mật khẩu không chính xác.',
  ACCOUNT_DISABLED: 'Tài khoản đã bị vô hiệu hóa. Vui lòng liên hệ quản trị viên.',
  EXISTED_EMAIL: 'Email này đã được sử dụng. Vui lòng dùng email khác hoặc đăng nhập.',
  EXISTED_PHONE_NUMBER: 'Số điện thoại này đã được sử dụng. Vui lòng đăng nhập.',
  UNAUTHORIZED: 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.',
  REFRESH_FAILED: 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.',
  TOKEN_MISSING: 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.',
  FORBIDDEN: 'Bạn không có quyền thực hiện thao tác này.',
  NETWORK_ERROR: 'Không thể kết nối máy chủ. Vui lòng kiểm tra kết nối và thử lại.',
};

export function authErrorMessage(error: unknown): string {
  return error instanceof AuthError
    ? messages[error.code] || error.message
    : 'Đã có lỗi xảy ra. Vui lòng thử lại.';
}
