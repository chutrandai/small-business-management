# Kế hoạch triển khai Giao diện Quản lý Đơn hàng (Order Management)

## 1. Mục tiêu
Triển khai giao diện khởi tạo và quản lý đơn hàng dựa trên tài liệu `URD.md` của nghiệp vụ Quản lý đơn hàng chi tiết.

## 2. Các file đã thêm mới
- `order-frontend/src/components/OrderManagement.tsx`: Màn hình danh sách đơn hàng và bộ lọc tìm kiếm.
- `order-frontend/src/components/OrderFormModal.tsx`: Modal pop-up xử lý luồng thêm mới đơn hàng có tính tự động tính toán tổng tiền từ danh sách sản phẩm.

## 3. Các file đã modify
- `order-frontend/src/App.tsx`: Cập nhật layout, sử dụng `Tabs` để chuyển đổi qua lại giữa màn hình "Khách hàng" và "Đơn hàng".
- `order-frontend/src/services/api.ts`: Bổ sung DTOs và các hàm gọi API tương tác tới hệ thống Backend (OrderController).
