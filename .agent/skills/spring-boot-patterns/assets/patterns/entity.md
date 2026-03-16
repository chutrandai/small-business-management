# Entity Design Patterns & Best Practices

Sử dụng template này khi tạo các lớp Persistence Entity kết nối với cơ sở dữ liệu qua Spring Data JPA.

## Entity Template
```java
@Getter
@Setter
@ToString
@RequiredArgsConstructor
@Entity
@Table(name = "table_name")
public class YourEntity {

    @Id
    @Schema(description = "ID duy nhất của bản ghi", example = "1")
    private Long id;

    @Column(nullable = false)
    @Schema(description = "Tên hiển thị", example = "Sample Name")
    private String name;

    @Column(name = "created_at", updatable = false)
    @Schema(description = "Thời điểm tạo bản ghi")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}