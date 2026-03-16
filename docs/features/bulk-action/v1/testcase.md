# Test Cases: Hệ Thống Xử Lý Thanh Toán Hàng Loạt (Bulk Action)

| Thông tin | Chi tiết |
| :--- | :--- |
| **Epic** | Xử lý Thanh toán hàng loạt |
| **Feature** | Lựa chọn đơn hàng & Quyết toán linh hoạt |
| **Định dạng** | Markdown (.md) |
| **Trạng thái** | Sẵn sàng cho Testing |

---

## I. Feature: Lựa chọn đơn hàng & Tính toán nhanh (UI/UX)

### 1. Nhóm: Thao tác Checkbox & Sticky Bar
| ID | Tên Test Case | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- |
| **TC-BLK-01** | Chọn hàng loạt (Select All) | Nhấn vào checkbox trên thanh tiêu đề đầu bảng. | Tất cả đơn hàng đang hiển thị được chọn. Sticky Bar xuất hiện ở dưới màn hình. | High |
| **TC-BLK-02** | Hiển thị thông tin Sticky Bar | Chọn ngẫu nhiên 3 đơn hàng với tổng tiền lần lượt là 100k, 200k, 150k. | Sticky Bar hiển thị đúng: "Đã chọn: 3 đơn" và "Tổng thanh toán: 450.000 VNĐ". | Critical |
| **TC-BLK-03** | Hủy chọn đơn hàng (Deselect) | Bỏ tích 1 đơn hàng trong danh sách đã chọn. | Số lượng đơn và tổng tiền trên Sticky Bar tự động giảm trừ tương ứng ngay lập tức. | High |

---

## II. Feature: Quyết toán linh hoạt (Business Logic)

### 2. Nhóm: Thanh toán trực tiếp (Tiền mặt/Chuyển khoản)
| ID | Tên Test Case | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- |
| **TC-PAY-01** | Quyết toán trực tiếp thành công | 1. Chọn 5 đơn hàng<br>2. Nhấn "Quyết toán"<br>3. Chọn "Thanh toán trực tiếp" | - Tất cả đơn hàng chuyển sang trạng thái **Paid**.<br>- Không có thay đổi nào xảy ra với Số dư tiền ứng của khách hàng. | High |

### 3. Nhóm: Trừ vào khoản ứng trước (Credit Balance)
| ID | Tên Test Case | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- |
| **TC-PAY-02** | Trừ tiền ứng thành công | 1. Khách có số dư: 1.000.000<br>2. Chọn 2 đơn tổng: 600.000<br>3. Chọn "Trừ vào khoản ứng trước" | - Các đơn hàng chuyển sang trạng thái **Paid**.<br>- Số dư khách hàng còn lại: 400.000. | Critical |
| **TC-PAY-03** | Xử lý khi số dư tiền ứng không đủ | 1. Khách có số dư: 200.000<br>2. Chọn các đơn tổng: 500.000<br>3. Chọn "Trừ vào khoản ứng trước" | Hệ thống báo lỗi "Số dư không đủ để quyết toán hàng loạt". Không đơn hàng nào bị đổi trạng thái. | Critical |
| **TC-PAY-04** | Quyết toán hàng loạt cho nhiều khách hàng khác nhau | 1. Chọn 3 đơn của Khách A, 2 đơn của Khách B<br>2. Chọn "Trừ vào khoản ứng trước" | Hệ thống thực hiện trừ tiền tương ứng vào ví của từng khách hàng. Nếu 1 trong 2 khách không đủ tiền, toàn bộ giao dịch phải Rollback. | High |

---

## III. Edge Cases & Security (Trường hợp biên)

### 4. Nhóm: Ràng buộc trạng thái & Toàn vẹn dữ liệu
| ID | Tên Test Case | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- |
| **TC-EC-01** | Chọn đơn hàng đã thanh toán để quyết toán lại | Cố tình dùng bộ lọc để chọn 1 đơn đã có trạng thái **Paid** và thực hiện quyết toán. | Hệ thống loại bỏ đơn đó khỏi luồng xử lý hoặc báo lỗi "Đơn hàng đã được thanh toán". | Medium |
| **TC-EC-02** | Mất kết nối khi đang xử lý hàng loạt | Thực hiện quyết toán cho 50 đơn hàng và ngắt mạng giữa chừng. | Dữ liệu phải đảm bảo tính Atomic: Hoặc là 50 đơn cùng Paid, hoặc không đơn nào bị đổi trạng thái. Tránh tình trạng Paid một nửa. | High |

---

## IV. Ghi chú cho Developer

> [!CAUTION]
> 1. **Hiệu năng (Performance):** Khi xử lý hàng loạt (>100 đơn), cần sử dụng `Batch Update` trong Database để tránh treo hệ thống.
> 2. **Xác nhận (Confirmation):** Luôn hiển thị một Pop-up xác nhận cuối cùng kèm theo tổng số tiền trước khi thực hiện thay đổi dữ liệu thực tế.
> 3. **Audit Log:** Phải ghi lại vết (Log) ai là người thực hiện quyết toán hàng loạt này và phương thức thanh toán là gì.