# Chi tiết quy trình xử lý Logic (Workthrough) - Customer Info

## 1. Flow tạo mới Khách hàng (Create Customer)
**Data Flow:**
1. Client gọi **POST** `/api/v1/customers` với body là JSON chứa `name`, `phone`, `address`.
2. Dữ liệu đi qua Validation tại Controller. Nếu lỗi, `GlobalExceptionHandler` bắn mã **400 Bad Request** với chi tiết lỗi.
3. Logic nhảy vào `CustomerServiceImpl.createCustomer()`.
4. Gọi `customerRepository.existsByPhone()` để kiểm tra số điện thoại (Rule Validate).
	* **Logic:** Nếu phone đã tồn tại $\rightarrow$ Ném *DuplicatePhoneException*.
5. Khởi tạo `Customer` Entity và set *CreditBalance* = 0 mặc định $\rightarrow$ Lưu vào database.
6. Controller trả về `CustomerResponse` kèm mã **201 Created**.

## 2. Flow Nạp tiền (Deposit Credit)
**Data Flow:**
1. Client gọi **POST** `/api/v1/customers/{id}/deposit` với logic cộng dồn số dư.
2. Dữ liệu đi vào `CustomerServiceImpl.depositCredit()`.
3. Kiểm tra số tiền âm / số chữ bằng DTO Validation và logic kiểm tra `amount <= 0`.
4. Lấy thực thể customer bằng cơ chế Locking (để chặn Concurrency Issues): 
	* `customerRepository.findByIdLock(id)` với phương thức có `@Lock(PESSIMISTIC_WRITE)`.
5. Thực hiện cộng số dư tiền ứng: `creditBalance.add(amount)`.
6. Lưu lại vào DataBase thông qua Hibernate (Tự động cập nhật Object trạng thái Persistent).
7. Ghi lại dữ liệu mới vào `TransactionHistory` (với Type = "DEPOSIT").
8. Đóng Transaction Commit. 

## 3. Các quyết định kiến trúc cốt lõi
1. **Concurrency Control**: Sử dụng `@Lock(LockModeType.PESSIMISTIC_WRITE)` trên table `Customer` mỗi khi update số dư tiền ứng. Chống lỗi hai request cùng truy xuất rồi ghi đè lên số dư của nhau (Cover Test Case 09).
2. **Transaction Integrity**: Sử dụng `@Transactional` trên các Service methods để đảm bảo ACID khi thay đổi tiền ứng và ghi lịch sử giao dịch. Nếu thao tác nào gặp lỗi hoặc ném Exception, dữ liệu sẽ tự động Rollback hoàn toàn (Cover Test Case 10).
3. **Exception Handling Tách Biệt**: GlobalExceptionHandler (RestControllerAdvice) đóng vai trò gom toàn bộ Exception để cấu trúc lại Data Error. Controller không cần phải `try/catch` dài dòng.
4. **Kiểu dữ liệu Tiền Tệ**: Sử dụng `BigDecimal` thay vì `Float/Double` để tránh sai số dấu phẩy động cho các con số tiền tệ. Scale được thiết kế 19 và precision 2.
