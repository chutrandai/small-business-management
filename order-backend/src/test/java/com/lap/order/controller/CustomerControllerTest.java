package com.lap.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lap.order.dto.CustomerDepositRequest;
import com.lap.order.dto.CustomerRequest;
import com.lap.order.dto.CustomerResponse;
import com.lap.order.exception.DuplicatePhoneException;
import com.lap.order.service.CustomerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.util.List;
import java.util.Arrays;

@WebMvcTest(CustomerController.class)
public class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CustomerService customerService;

    @Test
    @DisplayName("TC-01: Tạo mới khách hàng thành công")
    void testCreateCustomer_Success() throws Exception {
        CustomerRequest request = new CustomerRequest("Nguyen Van A", "0901234567", "123 Street");
        CustomerResponse response = new CustomerResponse(1L, "Nguyen Van A", "0901234567", "123 Street", BigDecimal.ZERO);

        Mockito.when(customerService.createCustomer(any(CustomerRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.creditBalance").value(0));
    }

    @Test
    @DisplayName("TC-02: Kiểm tra validate trường bắt buộc (Không nhập tên)")
    void testCreateCustomer_EmptyName_ShouldFail() throws Exception {
        CustomerRequest request = new CustomerRequest("", "0901234567", "123 Street");

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    @DisplayName("TC-03: Kiểm tra trùng lặp Số điện thoại")
    void testCreateCustomer_DuplicatePhone_ShouldFail() throws Exception {
        CustomerRequest request = new CustomerRequest("Nguyen Van B", "0901234567", "123 Street");

        Mockito.when(customerService.createCustomer(any(CustomerRequest.class)))
                .thenThrow(new DuplicatePhoneException("Số điện thoại đã tồn tại"));

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Số điện thoại đã tồn tại"));
    }

    @Test
    @DisplayName("TC-04: Nạp tiền ứng thành công")
    void testDepositCredit_Success() throws Exception {
        CustomerDepositRequest request = new CustomerDepositRequest(new BigDecimal("5000000"));

        mockMvc.perform(post("/api/v1/customers/1/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        Mockito.verify(customerService).depositCredit(eq(1L), eq(new BigDecimal("5000000")));
    }

    @Test
    @DisplayName("TC-05: Validate số tiền nạp không hợp lệ (số âm)")
    void testDepositCredit_NegativeAmount_ShouldFail() throws Exception {
        CustomerDepositRequest request = new CustomerDepositRequest(new BigDecimal("-100"));

        mockMvc.perform(post("/api/v1/customers/1/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").exists());
    }
    @Test
    @DisplayName("TC-11: Lấy danh sách khách hàng")
    void testGetCustomers_Success() throws Exception {
        List<CustomerResponse> responses = Arrays.asList(
                new CustomerResponse(1L, "Nguyen Van A", "0901234567", "123 Street", BigDecimal.ZERO),
                new CustomerResponse(2L, "Tran Thi B", "0912345678", "456 Ave", new BigDecimal("50000"))
        );

        Mockito.when(customerService.getAllCustomers()).thenReturn(responses);

        mockMvc.perform(get("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Nguyen Van A"))
                .andExpect(jsonPath("$[1].name").value("Tran Thi B"));
    }
}
