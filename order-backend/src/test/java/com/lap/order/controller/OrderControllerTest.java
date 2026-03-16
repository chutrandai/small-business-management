package com.lap.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lap.order.dto.OrderRequest;
import com.lap.order.dto.OrderItemRequest;
import com.lap.order.dto.BulkPaymentRequest;
import com.lap.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OrderService orderService;

    private OrderRequest validRequest;

    @BeforeEach
    void setUp() {
        OrderItemRequest item = new OrderItemRequest();
        item.setProductName("Rau");
        item.setQuantity(2);
        item.setUnitPrice(new BigDecimal("20000"));

        validRequest = new OrderRequest();
        validRequest.setCustomerId(1L);
        validRequest.setCreatedDate(LocalDate.now());
        validRequest.setItems(List.of(item));
    }

    // TC-OR-03: Kiểm tra validate dữ liệu đầu vào (Số lượng âm/0)
    @Test
    void createOrder_InvalidQuantity_ShouldReturnBadRequest() throws Exception {
        validRequest.getItems().get(0).setQuantity(0);

        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.message").value("Dữ liệu không hợp lệ"));
    }

    // TC-OR-03: Kiểm tra validate dữ liệu đầu vào (Giá âm)
    @Test
    void createOrder_InvalidPrice_ShouldReturnBadRequest() throws Exception {
        validRequest.getItems().get(0).setUnitPrice(new BigDecimal("-10000"));

        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRequest)))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.message").value("Dữ liệu không hợp lệ"));
    }

    // TC-LS-01, TC-LS-02, TC-FT-01, TC-FT-02, TC-FT-03: API lấy danh sách với filter
    @Test
    void getOrders_WithFilters_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/orders")
                .param("customerName", "Nguyễn Văn A")
                .param("startDate", "2026-03-01")
                .param("endDate", "2026-03-05")
                .param("status", "Unpaid")
                .param("page", "0")
                .param("size", "10"))
               .andExpect(status().isOk());
    }

    // --- BULK ACTION TESTS ---
    // TC-PAY-01, TC-PAY-02: API xử lý Bulk Pay thành công
    @Test
    void bulkPay_ValidRequest_ShouldReturnOk() throws Exception {
        BulkPaymentRequest request = new BulkPaymentRequest();
        request.setOrderIds(Arrays.asList(1L, 2L));
        request.setPaymentMethod("DIRECT");

        mockMvc.perform(post("/api/orders/bulk-pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk());
    }

    // Kiểm tra validate method
    @Test
    void bulkPay_InvalidPaymentMethod_ShouldReturnBadRequest() throws Exception {
        BulkPaymentRequest request = new BulkPaymentRequest();
        request.setOrderIds(Arrays.asList(1L, 2L));
        request.setPaymentMethod(null);

        mockMvc.perform(post("/api/orders/bulk-pay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.message").value("Dữ liệu không hợp lệ"));
    }
}
