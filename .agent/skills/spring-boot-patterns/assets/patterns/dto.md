# DTO Patterns

## Request/Response DTOs
```java
// Request DTO with validation
@Schema(description = "Yêu cầu tạo người dùng mới")
public record CreateUserRequest(
    @Schema(description = "Họ và tên đầy đủ", example = "Nguyễn Văn A")
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    String name,

    @Schema(description = "Địa chỉ email liên hệ", example = "nguyenvana@example.com")
    @NotBlank
    @Email(message = "Invalid email format")
    String email,

    @Schema(description = "Tuổi của người dùng", example = "25")
    @NotNull
    @Min(18)
    Integer age
) {}

@Schema(description = "Thông tin phản hồi người dùng")
public record UserResponse(
    @Schema(description = "ID duy nhất", example = "1")
    Long id,
    
    @Schema(description = "Họ và tên", example = "Nguyễn Văn A")
    String name,
    
    @Schema(description = "Email", example = "nguyenvana@example.com")
    String email,
    
    @Schema(description = "Thời điểm khởi tạo hệ thống")
    LocalDateTime createdAt
) {}
```

## MapStruct Mapper
```java
@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User entity);

    List<UserResponse> toResponseList(List<User> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    User toEntity(CreateUserRequest request);
}
```

---
