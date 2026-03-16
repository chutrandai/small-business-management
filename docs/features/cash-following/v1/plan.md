# Kế hoạch phát triển: Epic 4 - Theo dõi biến động dòng tiền (Cash Following)

## 1. Mục tiêu
Implement chức năng ghi nhận Lịch sử Giao dịch (Transaction History) mỗi khi có hành động nạp tiền (Deposit) và thanh toán bằng tiền ứng (Deduct), tuân thủ định dạng bài test được yêu cầu trong URD (TC-HIS-01, TC-HIS-02, TC-HIS-03).
Mọi file đều được tạo/chỉnh sửa thông qua chuẩn quy trình **TDD (Test-Driven Development)**: Viết Failing test trước, Update Source Code sau.

## 2. Danh sách các file được xử lý

### A. Entity và DTO
- **[MODIFY]** `src/main/java/com/lap/order/entity/TransactionHistory.java`
  - Bổ sung trường `balanceAfterTransaction` và `performedBy` theo TC-HIS-03.
- **[NEW]** `src/main/java/com/lap/order/dto/TransactionHistoryResponse.java`
  - Mapper DTO dùng để trả về API Detail.

### B. Service Layer
- **[MODIFY]** `src/main/java/com/lap/order/service/CustomerServiceImpl.java`
  - Cập nhật logic thuộc phương thức `depositCredit` & `deductCredit` lưu thêm số dư sau gd và người thực hiện "System".
- **[NEW]** `src/main/java/com/lap/order/service/TransactionHistoryService.java`
- **[NEW]** `src/main/java/com/lap/order/service/TransactionHistoryServiceImpl.java`
  - Khởi tạo Service để truy vấn Transaction History Detail sử dụng `findById`.

### C. Controller Layer
- **[NEW]** `src/main/java/com/lap/order/controller/TransactionHistoryController.java`
  - Expose REST API Endpoint: `GET /api/v1/transaction-history/{id}`.

### D. Test Layer
- **[MODIFY]** `src/main/java/com/lap/order/service/CustomerServiceTest.java`
  - Áp dụng `ArgumentCaptor` để Catch các Object TransactionHistory trước khi save để Verify Data Integrity tương tự TC-HIS-01 & TC-HIS-02. 
- **[NEW]** `src/main/java/com/lap/order/service/TransactionHistoryServiceTest.java`
  - Unit Test cho Service lấy data. Verify đúng Throw Exception khi Not Found.
- **[NEW]** `src/main/java/com/lap/order/controller/TransactionHistoryControllerTest.java`
  - Integration Test API sử dụng MockMvc, verify kết quả mapping các field đúng JSON Format. Cover test case Not Found Exception (400 Bad Request mapped from `IllegalArgumentException`).

## 3. Kết quả
- Quá trình Iteration Tests đã đạt 100% tỷ lệ PASS cho tất cả các kịch bản test đã nêu ở trên.
