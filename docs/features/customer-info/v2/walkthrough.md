# Walkthrough: Quản lý Thông tin Khách hàng & Tiền ứng

Tôi đã hoàn thành việc nâng cấp hệ thống Quản lý Khách hàng bao gồm cả phần Backend API và Frontend UI sử dụng Bootstrap đúng theo yêu cầu.

## Các thay đổi chính

### 1. Backend (Spring Boot)
- **API Mới**: Triển khai `GET /api/v1/customers` để lấy danh sách đầy đủ khách hàng.
- **TDD Compliance**: Cập nhật [testcase.md](file:///d:/Agent/smaill-order-management/workspace/docs/features/customer-info/v1/testcase.md) và bổ sung Unit Tests cho Controller/Service đảm bảo logic hoạt động chính xác.
- **Data Model**: Tích hợp map Entity sang DTO cho danh sách trả về.

### 2. Frontend (React + Bootstrap)
- **Framework**: Cài đặt và cấu hình `react-bootstrap`, `axios`.
- **UI Components**:
    - [CustomerManagement.tsx](file:///d:/Agent/smaill-order-management/workspace/order-frontend/src/components/CustomerManagement.tsx): Header, Button "Thêm khách hàng", và logic gọi API.
    - `Table`: Sử dụng Bootstrap Table render danh sách chuyên nghiệp (ID, Tên, SĐT, Địa chỉ, Số dư VNĐ).
    - `Modals`: Modal nhập liệu cho Thêm khách hàng và Nạp tiền ứng.
- **Routing/Config**: Cấu hình Vite proxy để gọi API backend không bị lỗi CORS.

## Kết quả Verification

- **Backend**: API `GET /customers` trả về đúng format JSON.
- **Frontend**: Giao diện render đẹp mắt, responsive. Các nút "Nạp tiền" và "Thêm khách hàng" hoạt động tốt, gọi đúng API backend và cập nhật UI ngay lập tức.

> [!TIP]
> Bạn có thể bắt đầu chạy thử nghiệm bằng lệnh `npm run dev` tại thư mục `order-frontend` và `mvn bootRun` (hoặc chạy qua IDE) tại `order-backend`.
