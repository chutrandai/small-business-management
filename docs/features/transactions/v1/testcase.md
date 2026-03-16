# Test Cases: Hệ Thống Quản Lý Đơn Hàng Chi Tiết

| Thông tin | Chi tiết |
| :--- | :--- |
| **Epic** | Quản lý Đơn hàng Chi tiết |
| **Feature** | Khởi tạo Đơn hàng & Bộ lọc Đơn hàng |
| **Định dạng** | Markdown (.md) |
| **Trạng thái** | Sẵn sàng cho Testing |

---

## I. Feature: Khởi tạo Đơn hàng (Order Creation)

### 1. Nhóm: Thông tin chung & Items
| ID | Tên Test Case | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- |
| **TC-OR-01** | Khởi tạo đơn hàng với 1 danh mục | 1. Chọn Khách hàng (A)<br>2. Chọn Ngày tạo<br>3. Thêm 1 sản phẩm (Rau), SL: 2, Đơn giá: 20.000<br>4. Nhấn Lưu | Hệ thống lưu đơn hàng thành công. Trạng thái mặc định là **Unpaid**. | High |
| **TC-OR-02** | Thêm không giới hạn danh mục | 1. Tạo đơn hàng<br>2. Nhấn nút "Thêm dòng" liên tục (VD: 10-20 dòng sản phẩm khác nhau) | Hệ thống cho phép thêm mới không giới hạn số lượng hàng hóa trong cùng 1 đơn. | Medium |
| **TC-OR-03** | Kiểm tra validate dữ liệu đầu vào | 1. Nhập Số lượng là số âm hoặc bằng 0<br>2. Nhập Đơn giá là ký tự chữ | Hệ thống báo lỗi "Dữ liệu không hợp lệ" và ngăn chặn việc lưu đơn hàng. | High |

### 2. Nhóm: Logic Tính toán Tự động
| ID | Tên Test Case | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- |
| **TC-OR-04** | Tự động tính Thành tiền danh mục | 1. Nhập sản phẩm A: SL 3, Đơn giá 15.000<br>2. Tab sang trường khác | Trường "Thành tiền" của dòng đó tự động hiển thị: **45.000**. | Critical |
| **TC-OR-05** | Tự động cộng dồn Tổng đơn hàng | 1. Dòng 1: Thành tiền 45.000<br>2. Thêm Dòng 2: Thành tiền 55.000 | Trường "Tổng tiền đơn hàng" tự động cập nhật là **100.000**. | Critical |
| **TC-OR-06** | Cập nhật tổng tiền khi xóa danh mục | 1. Đơn hàng đang có 2 dòng (Tổng 100k)<br>2. Thực hiện xóa Dòng 2 (55k) | Tổng tiền đơn hàng tự động giảm xuống còn **45.000**. | High |

---

## II. Feature: Quản lý & Bộ lọc Đơn hàng

### 3. Nhóm: Hiển thị & Sắp xếp
| ID | Tên Test Case | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- |
| **TC-LS-01** | Kiểm tra sắp xếp mặc định | 1. Truy cập danh sách đơn hàng | Đơn hàng mới nhất phải hiển thị ở trên cùng (Sắp xếp theo thời gian giảm dần). | Medium |
| **TC-LS-02** | Kiểm tra trạng thái mặc định | 1. Xem cột "Trạng thái" của các đơn hàng mới tạo | Tất cả đều hiển thị là **Unpaid**. | High |

### 4. Nhóm: Bộ lọc (Filtering)
| ID | Tên Test Case | Các bước thực hiện | Kết quả mong đợi | Mức độ |
| :--- | :--- | :--- | :--- | :--- |
| **TC-FT-01** | Lọc theo Tên khách hàng | 1. Nhập "Nguyễn Văn A" vào ô tìm kiếm | Danh sách chỉ hiển thị các đơn hàng của khách hàng "Nguyễn Văn A". | Medium |
| **TC-FT-02** | Lọc theo Ngày tạo | 1. Chọn khoảng ngày từ 01/03/2026 đến 05/03/2026 | Danh sách chỉ hiển thị các đơn hàng nằm trong khoảng thời gian đã chọn. | Medium |
| **TC-FT-03** | Lọc theo Trạng thái | 1. Chọn trạng thái "Unpaid" | Hệ thống lọc chính xác các đơn hàng chưa thanh toán. | Medium |

---

## III. Edge Cases (Trường hợp biên)

* **TC-EC-01:** Tạo đơn hàng nhưng không thêm bất kỳ danh mục