# Test Cases: Hệ Thống Theo Dõi Biến Động Dòng Tiền

| Thông tin | Chi tiết |
| :--- | :--- |
| **Epic** | Theo dõi biến động dòng tiền |
| **Feature** | Lịch sử Giao dịch & Quản lý Nợ/Dư ứng |
| **Định dạng** | Markdown (.md) |
| **Trạng thái** | Sẵn sàng cho Testing |

---

## I. Feature: Lịch sử Giao dịch (Transactions)

### 1. Nhóm: Ghi nhận tự động (Auto-logging)
| ID | Tên Test Case | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- |
| **TC-HIS-01** | Ghi nhận khi nạp tiền ứng | Thực hiện nạp 1.000.000 VNĐ cho khách hàng (Epic 1). | Hệ thống tự động tạo 1 bản ghi giao dịch: Loại "Nạp tiền" (DEPOSIT), Số tiền "+1.000.000". | High |
| **TC-HIS-02** | Ghi nhận khi thanh toán đơn hàng | Thực hiện quyết toán đơn hàng 500.000 VNĐ bằng Tiền ứng (Epic 3). | Hệ thống tạo bản ghi giao dịch: Loại "Thanh toán đơn hàng" (DEDUCT), Số tiền "-500.000". | High |
| **TC-HIS-03** | Tính toàn vẹn của bản ghi | Xem chi tiết một bản ghi giao dịch. | Phải hiển thị đầy đủ: Ngày giờ, Loại GD, Số tiền biến động, Số dư sau giao dịch, và Người thực hiện. | Medium |
