package com.lap.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequest {
    @NotBlank(message = "Tên không được để trống")
    private String name;
    
    @NotBlank(message = "SĐT không được để trống")
    private String phone;
    
    private String address;
}
