package com.lap.order.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemRequest {
    @NotBlank(message = "Dữ liệu không hợp lệ")
    private String productName;

    @NotNull(message = "Dữ liệu không hợp lệ")
    @Min(value = 1, message = "Dữ liệu không hợp lệ")
    private Integer quantity;

    @NotNull(message = "Dữ liệu không hợp lệ")
    @DecimalMin(value = "0.0", inclusive = false, message = "Dữ liệu không hợp lệ")
    private BigDecimal unitPrice;
}
