# Workthrough: Xử lý Logic Thanh toán hàng loạt (Bulk Action)

## 1. Flow hệ thống (Data Flow)
1. **Tiếp nhận Request**: 
   - `OrderController` nhận POST request tại `/api/orders/bulk-pay` có chứa List `orderIds` và type `paymentMethod` (DIRECT/CREDIT).
   - Kiểm tra Validation (Không rỗng/null) bằng Bean Validation.
2. **Kiểm tra trạng thái đơn hàng**:
   - `OrderService.bulkPay` tìm List `Order` từ DB (bằng `OrderRepository.findAllById`).
   - Duyệt vòng lặp: Nếu có bất kỳ đơn nào có User Status = `Paid`, hệ thống throws `IllegalArgumentException` và hủy giao dịch ngay lập tức (Atomic).
3. **Phân nhánh xử lý theo phương thức thanh toán**:
   - Khách chọn **DIRECT**: Bỏ qua bước thanh toán trừ quỹ.
   - Khách chọn **CREDIT**:
     - Nhóm tổng tiền phải thu theo từng `customerId` bằng `HashMap`.
     - Gọi qua `CustomerService.deductCredit` để trừ tiền vào quỹ Credit của từng khách hàng.
     - Nếu bất kì khách nào không đủ tiền -> `InsufficientBalanceException` (Rollback toàn bộ).
4. **Cập nhật trạng thái**:
   - Duyệt vòng lặp cập nhật `status = "Paid"` cho toàn bộ order.
   - Gọi `OrderRepository.saveAll(orders)` để batch update.

## 2. Quyết định kỹ thuật (Technical Decisions)
- **Grouping theo Customer**: Thay vì trừ tiền quỹ sau mỗi vòng lặp `order` tốn N query Update `Customer`, hệ thống gom nhóm (group by `customerId`) để trừ một lần duy nhất. Giúp tiết kiệm query và tránh lỗi.
- **Rollback Consistency**: Annotation `@Transactional` được đặt tại hàm `bulkPay`. Khi gặp bất cứ Exception nào (Ví dụ `InsufficientBalanceException`, hoặc DB lỗi), mọi Update trạng thái Order và trừ tiền Credit đều được Rollback nguyên vẹn. Đảm bảo tính ACID của Transaction (Edge case: mất mạng).
