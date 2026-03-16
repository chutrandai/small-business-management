package com.lap.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class OrderRequest {
    @NotNull(message = "Dữ liệu không hợp lệ")
    private Long customerId;
    
    @NotNull(message = "Dữ liệu không hợp lệ")
    private LocalDate createdDate;
    
    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    private List<OrderItemRequest> items;
}
