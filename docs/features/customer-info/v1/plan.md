# Kế hoạch triển khai (Implementation Plan) - Customer Info

## 1. Mục tiêu
Triển khai tính năng quản lý hồ sơ và tiền ứng của Khách hàng (Epic 1) theo nguyên tắc TDD và đảm bảo pass 100% bộ Test Cases đã định sẵn trong `testcase.md`.

## 2. Quy trình đã thực hiện
1. **Red Phase**: Tạo bộ Unit/Integration Tests `CustomerControllerTest.java` và `CustomerServiceTest.java` bao phủ 10 kịch bản test.
2. **Green Phase**: Phát triển Entity, Repository, DTO, Exception Handler, Service và Controller để pass tests.
3. **Refactor Phase**: Đảm bảo tuân thủ cấu trúc thư mục và patterns của Spring Boot framework (RestControllerAdvice, Service, Transactional).

## 3. Danh sách file được thêm mới / chỉnh sửa
### 3.1. Entity Layer
* `[NEW]` src/main/java/com/lap/order/entity/Customer.java
* `[NEW]` src/main/java/com/lap/order/entity/TransactionHistory.java

### 3.2. Data Access Layer
* `[NEW]` src/main/java/com/lap/order/repository/CustomerRepository.java
* `[NEW]` src/main/java/com/lap/order/repository/TransactionHistoryRepository.java

### 3.3. DTO Layer
* `[NEW]` src/main/java/com/lap/order/dto/CustomerRequest.java
* `[NEW]` src/main/java/com/lap/order/dto/CustomerResponse.java
* `[NEW]` src/main/java/com/lap/order/dto/CustomerDepositRequest.java

### 3.4. Exception & Handler Layer
* `[NEW]` src/main/java/com/lap/order/exception/DuplicatePhoneException.java
* `[NEW]` src/main/java/com/lap/order/exception/InsufficientBalanceException.java
* `[NEW]` src/main/java/com/lap/order/exception/GlobalExceptionHandler.java

### 3.5. Business Service Layer
* `[NEW]` src/main/java/com/lap/order/service/CustomerService.java
* `[NEW]` src/main/java/com/lap/order/service/CustomerServiceImpl.java

### 3.6. Controller Layer
* `[NEW]` src/main/java/com/lap/order/controller/CustomerController.java
