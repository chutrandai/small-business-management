# Workthrough: Giao diện Quản lý Đơn hàng (Order Management UI)

## 1. Luồng xử lý logic (Data flow)
### Khởi tạo đơn hàng:
1. Người dùng bấm nút "Tạo đơn hàng". Modal `OrderFormModal` mở lên.
2. Form sẽ tự động gọi API `customerApi.getAll()` để hiển thị danh sách khách hàng vào Dropdown.
3. Người dùng nhập chọn khách hàng, chọn ngày tạo đơn (mặc định hôm nay).
4. Người dùng thêm hàng hóa (Tên, Số lượng, Đơn giá). Mỗi khi thay đổi hàng hóa, React component tự động tính `Thành tiền` của từng dòng và `Tổng tiền` đơn hàng. 
5. Bấm "Lưu Đơn hàng", hệ thống sẽ format thành `OrderRequest` (có kèm `customerId`, `createdDate` và array `items`) và gọi qua API `orderApi.createOrder()`
6. Sau khi thành công, modal đóng lại, và gọi lại hàm `fetchOrders()` để tải danh sách mới nhất.

### Tra cứu đơn hàng:
1. Màn hình mặc định hiển thị Table list 50 orders mới nhất (`page=0, size=50`).
2. Filter state lưu các trạng thái `customerName`, `status`, `startDate`, `endDate`.
3. Bất cứ khi nào Filter component thay đổi, hook `useEffect` sẽ gọi lại API `getOrders` với các tham số tương ứng, giúp tìm kiếm ngay lập tức (instant feedback).

## 2. Quyết định kỹ thuật
1. **React Bootstrap Tabs**: Để tích hợp chức năng mới vào ứng dụng dễ dàng mà không cồng kềnh thêm react-router, sử dụng `Tabs` component tại `App.tsx` là giải pháp hữu hiệu.
2. **Computed totals on Frontend**: Thay vì đẩy server tính toán giá trị giỏ hàng thông qua mạng, React xử lý hàm `calculateTotal()` ngay khi user nhập liệu để mang lại trải nghiệm instant. Server sẽ validate lại sau khi submit.
3. **Form Validation**: Ngăn chặn người dùng submit form nếu không có khách hàng hoặc sản phẩm lỗi (tên rỗng, đơn giá âm, số lượng bằng 0), tránh tốn tài nguyên gọi API vô ích.
