# Test Cases: Hệ Thống Quản Lý Khách Hàng & Tiền Ứng

| Thông tin | Chi tiết |
| :--- | :--- |
| **Epic** | Quản lý Thông tin Khách hàng & Tiền ứng |
| **Feature** | Hồ sơ Khách hàng & Số dư Tiền ứng |
| **Người soạn** | Senior QA Specialist |
| **Ngày tạo** | 13/03/2026 |
| **Trạng thái** | Draft |

---

## I. Danh sách Test Cases (TC)

### 1. Nhóm: Quản lý Hồ sơ Khách hàng
| ID | Tên Test Case | Điều kiện tiên quyết | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | Tạo mới khách hàng thành công | Admin đã đăng nhập | 1. Vào trang QL Khách hàng<br>2. Chọn 'Thêm mới'<br>3. Nhập Tên, SĐT, Địa chỉ hợp lệ<br>4. Nhấn 'Lưu' | Hệ thống báo thành công. Khách hàng hiển thị trong danh sách với **Credit Balance = 0**. | High |
| **TC-02** | Kiểm tra validate trường bắt buộc | Admin ở màn hình Thêm mới | 1. Để trống Tên hoặc SĐT<br>2. Nhấn 'Lưu' | Hệ thống báo lỗi tại các trường tương ứng. Không cho phép lưu dữ liệu rỗng. | Medium |
| **TC-03** | Kiểm tra trùng lặp Số điện thoại | Hệ thống đã có khách hàng với SĐT 0901234567 | 1. Tạo khách hàng mới với SĐT 0901234567<br>2. Nhấn 'Lưu' | Hệ thống báo lỗi "Số điện thoại đã tồn tại". | High |
| **TC-11** | Lấy danh sách khách hàng | Admin đã đăng nhập | 1. Gọi API lấy danh sách khách hàng | Hệ thống trả về danh sách đầy đủ khách hàng kèm thông tin chi tiết và số dư. | High |

---

### 2. Nhóm: Quản lý Nạp Tiền Ứng
| ID | Tên Test Case | Điều kiện tiên quyết | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-04** | Nạp tiền ứng thành công | Khách hàng tồn tại | 1. Chọn khách hàng<br>2. Nhập số tiền: 5.000.000<br>3. Xác nhận nạp | Số dư (Credit Balance) tăng thêm đúng 5.000.000. Ghi nhận lịch sử giao dịch. | High |
| **TC-05** | Validate số tiền nạp không hợp lệ | Đang ở form nạp tiền | 1. Nhập số tiền là chữ (abc) hoặc số âm (-100)<br>2. Nhấn xác nhận | Hệ thống ngăn chặn nhập liệu hoặc báo lỗi "Số tiền không hợp lệ". | Medium |

---

### 3. Nhóm: Logic Hệ Thống (Cộng dồn & Trừ dần)
| ID | Tên Test Case | Điều kiện tiên quyết | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-06** | Kiểm tra logic cộng dồn | Khách hàng đang có 1.000.000 | 1. Thực hiện nạp thêm 500.000 | Số dư mới cập nhật chính xác là 1.500.000. | Critical |
| **TC-07** | Kiểm tra logic trừ dần khi thanh toán | Khách hàng đang có 1.500.000 | 1. Tạo đơn hàng giá trị 300.000<br>2. Chọn thanh toán bằng Tiền ứng | Đơn hàng thành công. Số dư mới là 1.200.000. | Critical |
| **TC-08** | Xử lý khi số dư không đủ thanh toán | Khách hàng đang có 100.000 | 1. Tạo đơn hàng giá trị 200.000<br>2. Chọn thanh toán bằng Tiền ứng | Hệ thống báo lỗi "Số dư không đủ". Không trừ tiền, không tạo đơn thành công. | High |

---

## II. Các kịch bản biên & nâng cao (Edge Cases)

- **TC-09 (Concurrency):** Hai Admin cùng nạp tiền cho một khách hàng tại cùng một thời điểm (milisecond). 
    - *Kỳ vọng:* Hệ thống xử lý tuần tự (Locking), số dư cuối cùng phải là tổng của cả 2 lần nạp.
- **TC-10 (Transaction Rollback):** Đang trong quá trình trừ tiền ứng thì hệ thống gặp sự cố (mất mạng/sập DB).
    - *Kỳ vọng:* Dữ liệu phải được Rollback, không xảy ra tình trạng "tiền đã trừ nhưng đơn hàng chưa tạo".

---

## III. Ghi chú kỹ thuật (Dành cho Dev/Tester)

> [!IMPORTANT]
> - **Đơn vị tiền tệ:** Mặc định là VNĐ.
> - **Lưu trữ:** Số tiền phải được lưu ở dạng `Decimal(19, 2)` hoặc `BigDecimal` trong Java để tránh sai số dấu phẩy động.
> - **Audit Log:** Mọi hành động thay đổi Số dư tiền ứng đều phải có `User_ID` thực hiện và `Timestamp`.