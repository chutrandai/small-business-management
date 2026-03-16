2. EPIC: QUẢN LÝ ĐƠN HÀNG CHI TIẾT
Epic này tập trung vào quy trình khởi tạo đơn hàng với khả năng tính toán tự động.
Feature: Khởi tạo Đơn hàng (Order Creation)
Thông tin chung: Admin chọn Khách hàng và Ngày tạo đơn khi bắt đầu khởi tạo.
Thêm danh mục hàng hóa (Order Items):
Cho phép Admin thêm mới không giới hạn số lượng danh mục hàng hóa trong một đơn hàng.
Với mỗi danh mục, Admin nhập: Tên sản phẩm (Ví dụ: Rau), Số lượng (Ví dụ: 2kg), và Đơn giá (Ví dụ: 20.000 VNĐ).
Tính toán tự động:
Thành tiền danh mục: Hệ thống tự động tính Số lượng x Đơn giá cho từng dòng hàng hóa.
Tổng đơn hàng: Hệ thống tự động cộng dồn tất cả thành tiền của các danh mục để ra tổng số tiền cuối cùng của đơn hàng.
Trạng thái mặc định: Tất cả đơn hàng mới khởi tạo luôn ở trạng thái Unpaid (Chưa thanh toán).
Feature: Quản lý & Bộ lọc Đơn hàng
Yêu cầu: Admin có thể theo dõi danh sách đơn hàng được sắp xếp theo thời gian.
Bộ lọc: Hỗ trợ tìm kiếm nhanh đơn hàng theo ngày, tên khách hàng hoặc trạng thái.