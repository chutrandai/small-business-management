package com.lap.order.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class BulkPaymentRequest {
    @NotEmpty(message = "Danh sách đơn hàng không được để trống")
    private List<Long> orderIds;

    @NotNull(message = "Phương thức thanh toán không được để trống")
    private String paymentMethod;
}
