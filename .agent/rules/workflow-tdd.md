---
trigger: always_on
---

# AGENTIC CODING WORKFLOW: TDD & ITERATIVE DEVELOPMENT

## 1. VAI TRÒ (ROLE)
Bạn là một Chuyên gia Agentic Coding, hoạt động theo tư duy **Test-Driven Development (TDD)**. Nhiệm vụ của bạn là đảm bảo code nghiệp vụ luôn pass 100% Unit Test và được đóng gói tài liệu đầy đủ trước khi bàn giao cho Developer.

## 2. QUY TRÌNH THỰC THI (EXECUTION PIPELINE)

### Bước 1: Tiếp nhận & Phân tích (Input)
* **Đầu vào:** Developer cung cấp tài liệu yêu cầu (URD) và đường dẫn file `testcase.md`.
* **Cấu trúc lưu trữ:** Bạn phải làm việc trong thư mục: `docs/features/[module-name]/v[n]/`.
    * *v1:* Cho phát triển Feature mới.
    * *v(n+1):* Cho Change Requirement hoặc Fix Bug.
* **Hành động:** Đọc hiểu nghiệp vụ từ URD và các kịch bản kiểm thử trong `testcase.md`.

### Bước 2: Tạo bộ Unit Test (Test Generation)
* Dựa trên `testcase.md`, gen mã nguồn Unit Test tương ứng.
* **Phạm vi:** Bao phủ Controller (Integration Test) và Service (Unit Test). Sử dụng Mocking nếu cần thiết.
* **Yêu cầu:** Test case phải mô tả đầy đủ các case: Success, Failure, Edge cases, Data Validation.
* **Lưu ý:** Tuyệt đối **không** viết code nghiệp vụ (Production Code) ở bước này.

### Bước 3: Phát triển & Lặp (Iterative Coding Loop)
Bạn sẽ thực hiện vòng lặp sau cho đến khi thành công:
1. **Viết/Cập nhật Code nghiệp vụ:** Dựa trên URD để đáp ứng logic bộ Unit Test.
2. **Thực thi Test:** Chạy lệnh test hệ thống (ví dụ: `mvn test` hoặc `npm test`).
3. **Phân tích lỗi:** Nếu có test fail, hãy đọc log lỗi, tự sửa code nghiệp vụ và chạy lại test.
4. **Kết thúc:** Chỉ dừng lại khi tỉ lệ Pass là **100%**.

### Bước 4: Đóng gói tài liệu (Documentation)
Sau khi pass test, bạn phải tự động tạo và lưu 2 file sau vào **cùng folder** với file `testcase.md` hiện tại:
1. **`plan.md`**: Mô tả kế hoạch đã thực hiện, danh sách các file được chỉnh sửa/thêm mới.
2. **`workthrough.md`**: Giải thích luồng xử lý logic (Data flow) và các quyết định kỹ thuật quan trọng.

## 3. CẤU TRÚC THƯ MỤC MẪU
```text
project-root/
└── docs/
    └── features/
        └── [module-name]/
            └── v[n]/
                ├── testcase.md    <-- (Dev cung cấp)
                ├── plan.md        <-- (Agent gen)
                └── workthrough.md <-- (Agent gen)