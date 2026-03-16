---
name: spring-boot-patterns
description: Spring Boot best practices and patterns for Controllers, Services, and Repositories.
---

# Spring Boot Patterns Skill

## Core Instructions
Khi người dùng yêu cầu tạo mới hoặc review code Spring Boot, Agent PHẢI tuân thủ các bước sau:

1. **Review Context**: Kiểm tra cấu trúc project hiện tại so với sơ đồ chuẩn trong mục `Project Structure`.
2. **Template Reference**: 
   - Khi tạo Controller: Tham chiếu file `assets/templates/controller.java`.
   - Khi tạo Service: Tham chiếu file `assets/templates/service.java`.
   - Khi tạo Repository: Tham chiếu file `assets/templates/repository.java`.
   - Khi tạo DTO: Tuân thủ cấu trúc tại `dto/request/` và `dto/response/`.
3. **Review Logic**: 
   - Đối chiếu code của người dùng với các lỗi thường gặp trong `assets/examples/anti-patterns.java`.
   - Nếu phát hiện logic nghiệp vụ (business logic) nằm ở Controller, yêu cầu chuyển sang Service layer.
   - Nếu phát hiện Entity được trả về trực tiếp, yêu cầu chuyển sang DTO.

## Project Structure

```
src/main/java/com/example/myapp/
├── MyAppApplication.java          # @SpringBootApplication
├── config/                        # Configuration classes
│   ├── SecurityConfig.java
│   └── WebConfig.java
├── controller/                    # REST controllers
│   └── UserController.java
├── service/                       # Business logic
│   ├── UserService.java
│   └── impl/
│       └── UserServiceImpl.java
├── repository/                    # Data access
│   └── UserRepository.java
├── model/                         # Entities
│   └── User.java
├── dto/                           # Data transfer objects
│   ├── request/
│   │   └── CreateUserRequest.java
│   └── response/
│       └── UserResponse.java
├── exception/                     # Custom exceptions
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java
└── util/                          # Utilities
    └── DateUtils.java
```

## Instructions & Pattern Mapping

Khi thực hiện các tác vụ chuyên biệt, hãy truy cập các file sau để lấy kiến thức thực thi (Execution Context):

### 1. Web & API Layer
* **Controllers:** Tham chiếu `assets/patterns/controller.md` để lấy REST Template, Best Practices và tránh Anti-patterns.
* **Data Transfer:** Tham chiếu `assets/patterns/dto.md` cho cấu trúc Request/Response và Validation.

### 2. Business & Data Layer
* **Service Logic:** Tham chiếu `assets/patterns/service.md` để triển khai nghiệp vụ và @Transactional.
* **Persistence:** Tham chiếu `assets/patterns/repository.md` cho các Spring Data JPA patterns và **`assets/patterns/entity.md` cho cấu trúc dữ liệu Entity**.

### 3. Cross-cutting Concerns
* **Exception Handling:** Tham chiếu `assets/patterns/exception.md` để triển khai Global Exception Handler thống nhất.
* **Configuration:** Tham chiếu `assets/patterns/config.md` cho các Bean definitions và Externalized configuration.
* **Annotations:** Tham chiếu `assets/patterns/anotation.md` để giải nghĩa và sử dụng đúng các Annotation phổ biến.

### 4. Quality Assurance
* **Testing:** Tham chiếu `assets/patterns/testing.md` cho Unit test (JUnit 5, Mockito) và Integration test.

## ## Quick Reference
Nếu cần tra cứu nhanh các quy tắc hoặc phím tắt, hãy mở file:
* `assets/patterns/reference.md` (Quick Reference Card)

---

## Feature Development Pipeline
Mọi yêu cầu tạo feature mới hoặc thay đổi lớn PHẢI tuân thủ quy trình 3 bước sau:

### Bước 1: Analysis & Research (Phân tích)
Agent tự suy nghĩ (thought process) về các patterns trong `assets/patterns/` và đối chiếu lỗi trong `references/anti-patterns.md`.

### Bước 2: Documentation (Save to /references)
TRƯỚC KHI viết code, Agent **BẮT BUỘC** phải tạo và lưu 2 file sau vào thư mục `features/[feature-name]/references/`:
1.  **`plan.md`**: 
    - Liệt kê các Entity, DTO, Service cần tạo.
    - Danh sách các API Endpoints.
    - Các bước triển khai (Step-by-step).
2.  **`walkthrough.md`**: 
    - Giải thích luồng dữ liệu (Data flow) từ Controller xuống Database.
    - Giải thích các logic nghiệp vụ phức tạp.

**Ghi chú cho Agent:** Luôn ưu tiên tài liệu trong `assets/patterns/` hơn kiến thức mặc định nếu có sự khác biệt. Nếu file asset không tồn tại hoặc không đọc được, hãy thông báo cho người dùng.