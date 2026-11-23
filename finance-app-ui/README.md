# Finance App UI

Frontend Angular cho finance-app-project, tổ chức theo Clean Architecture.

## Môi trường

Angular/CLI 22.3.x, TypeScript strict, SCSS, npm.
Node tương thích: ^22.22.3, ^24.15.0 hoặc ^26.0.0.
Dùng Node 24.22.0 khi phát triển hiện tại.

## Chạy cục bộ

Từ finance-app-ui:

```powershell
npm.cmd ci
npm.cmd start
```

Hoặc chạy Angular CLI cục bộ:

```powershell
.\node_modules\.bin\ng.cmd serve
```

Mở http://localhost:4200; trang gốc chuyển tới /auth/sign-in.
Đăng ký ở /auth/sign-up. Hai tab hỗ trợ URL riêng và nút Back/Forward của trình duyệt.

## Backend

Khởi động Spring Boot riêng. Dev server proxy /api/** tới http://localhost:8080.
Cấu hình nằm ở proxy.conf.json. Sau khi sửa proxy hoặc thêm cấu hình lần đầu, khởi động lại ng serve.
Nếu backend chạy cổng khác, sửa target trong file này.

API_BASE_URL tại src/app/core/config/api.config.ts mặc định là /api.
Production cần reverse proxy /api tới backend hoặc cấu hình base URL/CORS tương ứng.

## Build

```powershell
npm.cmd run build
```

Đầu ra: dist/finance-app-ui/browser.

## Auth

Đã có đăng ký, đăng nhập, lỗi từng trường, hiện/ẩn mật khẩu, khôi phục phiên cookie và đăng xuất.
Sau xác thực, giao diện hiển thị thẻ thông tin phiên. Chưa có dashboard tài chính.
Ảnh minh họa được giữ trong public/images.

[Kiến trúc, hợp đồng API và giới hạn của module](src/app/features/auth/README.md).

Các tầng:

- domain: mô hình và cổng repository.
- application: use case.
- infrastructure: HTTP adapter và xử lý phiên.
- presentation: component, form và state.
- auth.providers.ts: nối các dependency.

Quên mật khẩu và tùy chọn remember-me riêng chưa có API.
Consent hiện chỉ được kiểm tra ở giao diện; backend chưa lưu bằng chứng đồng ý.
Các API tài chính, mô hình chấm điểm, CSV và AI chưa triển khai.
Không tạo file test theo yêu cầu dự án.

Nguồn nghiệp vụ:
../finance-app-server/src/main/java/com/fianceapp/api/codex/PROJECT_BUSINESS_REQUIREMENTS.md
