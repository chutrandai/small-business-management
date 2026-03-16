# Walkthrough Logic: Epic 4 - Theo dõi biến động dòng tiền

## 1. Giới thiệu
Tài liệu này giải thích Data Flow và các quyết định kỹ thuật nhằm giải quyết yêu cầu ghi nhận "Lịch sử giao dịch" (Transaction History) tự động khi có biến động Credit Balance của Customer, cùng với API truy xuất chi tiết thông tin giao dịch.

## 2. Luồng xử lý logic (Data Flow)

### 2.1. Nạp tiền ứng (Deposit)
1. Request được Controller (hoặc Admin Dashboard) gửi đi đến `CustomerService.depositCredit(customerId, amount)`.
2. Truy vấn khách hàng và lock (PESSIMISTIC_WRITE) để giải quyết Concurrency issue (đã có từ các luồng trước).
3. Update số dư mới của khách hàng `creditBalance = creditBalance.add(amount)`.
4. Tạo record `TransactionHistory`:
   - `customerId` = id truyền vào
   - `amount` = số tiền Deposit
   - `transactionType` = "DEPOSIT"
   - `balanceAfterTransaction` = Dư nợ vừa update của Customer.
   - `performedBy` = "System" (Do thiếu SecurityContext, tạm gán System).
5. Lưu xuống Database thông qua `TransactionHistoryRepository.save(...)`.

### 2.2. Trừ tiền thanh toán (Deduct)
1. Tương tự Deposit nhưng thực hiện tại `CustomerService.deductCredit(customerId, amount)`.
2. Sau khi Validate số dư khả dụng, Update `creditBalance` = `creditBalance.subtract(amount)`.
3. Tạo record `TransactionHistory`:
   - `amount` = số tiền Deduct (Chuyển thành NEGATE âm như yêu cầu để rạch ròi - `amount.negate()`).
   - `transactionType` = "DEDUCT".
   - `balanceAfterTransaction` = Số dư vừa update.
4. Lưu xuống Database.

### 2.3. Xem chi tiết (Transaction History Details)
1. HTTP GET Call `GET /api/v1/transaction-history/{id}` được routing vào `TransactionHistoryController`.
2. Service layer `TransactionHistoryService` sẽ xử lý gọi xuống Repository: `findById(id)`.
3. **Thành công (Success):** Map Entity sang DTO `TransactionHistoryResponse` bao gồm tất cả thông tin như thời gian thực hiện, số dư sau GD, người thực hiện. (Cover TC-HIS-03).
4. **Thất bại (Not Found):** Ném ra `IllegalArgumentException("Not found")`. Dựa trên Config của `GlobalExceptionHandler`, exception này tự động return format JSON Error có `status 400 Bad Request`.

## 3. Các quyết định Kỹ thuật (Technical Decisions)
- Sử dụng **Mockito `ArgumentCaptor`** trong testing, thay vì return Mock cho `save()`: Vì tính chất Repository không trả về Entity mới được sinh động, để có thể tracking tính chính xác của Request truyền tới Data Layer ta capture input Parameter Object và tiến hành assertion trên Capture đó.
- Maintain **Exception Handling đồng bộ**: Sử dụng `IllegalArgumentException` chung cho Not Found Exception. 
- Schema Model không lạm dụng Cascade: Transaction History sinh ra là Insert-Only Logs (độc lập), không có Lifecycle ràng buộc Cascade All từ Customer. Dễ Archive và CleanUp Logs.
