# Kế hoạch & Danh sách thay đổi: Tính năng Bulk Action

## 1. Mục tiêu
Thực hiện chức năng thanh toán hàng loạt (Bulk Action) cho Admin quản lý đơn hàng. Chức năng hỗ trợ 2 phương thức:
- **DIRECT**: Thanh toán trực tiếp (không thay đổi số dư ứng trước).
- **CREDIT**: Trừ vào số tiền ứng trước (Credit Balance) của khách hàng.

## 2. Các file đã thêm mới
- `order-backend/src/main/java/com/lap/order/dto/BulkPaymentRequest.java`: DTO nhận request từ Frontend báo gồm list `orderIds` và `paymentMethod`.

## 3. Các file đã chỉnh sửa
- `order-backend/src/main/java/com/lap/order/service/OrderService.java`: 
  - Inject `CustomerService`.
  - Thêm phương thức `bulkPay` để xử lý logic thanh toán hàng loạt theo phương thức tương ứng.
- `order-backend/src/main/java/com/lap/order/controller/OrderController.java`:
  - Thêm API `POST /api/orders/bulk-pay`.
- `order-backend/src/test/java/com/lap/order/service/OrderServiceTest.java`: 
  - Thêm 5 unit tests theo tài liệu `testcase.md`: DIRECT, CREDIT, CREDIT (không đủ số dư), CREDIT cho nhiều khách hàng, Order đã thanh toán.
- `order-backend/src/test/java/com/lap/order/controller/OrderControllerTest.java`: 
  - Thêm API tests kiểm tra validate đầu vào (Validation) và xử lý thành công Bulk Pay.
