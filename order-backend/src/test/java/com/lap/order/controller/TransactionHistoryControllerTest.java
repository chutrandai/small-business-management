package com.lap.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lap.order.dto.TransactionHistoryResponse;
import com.lap.order.service.TransactionHistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionHistoryController.class)
public class TransactionHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionHistoryService transactionHistoryService;

    @Autowired
    private ObjectMapper objectMapper;

    private TransactionHistoryResponse response;

    @BeforeEach
    void setUp() {
        response = new TransactionHistoryResponse(
                1L, 1L, new BigDecimal("500000"), "DEPOSIT",
                new BigDecimal("1500000"), "System", LocalDateTime.now()
        );
    }

    @Test
    @DisplayName("TC-HIS-03: Lấy chi tiết lịch sử giao dịch qua API")
    void testGetTransactionById_Success() throws Exception {
        when(transactionHistoryService.getTransactionById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/transaction-history/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.amount").value(500000))
                .andExpect(jsonPath("$.transactionType").value("DEPOSIT"))
                .andExpect(jsonPath("$.balanceAfterTransaction").value(1500000))
                .andExpect(jsonPath("$.performedBy").value("System"));
    }

    @Test
    @DisplayName("Lấy chi tiết giao dịch không tồn tại trả về 400")
    void testGetTransactionById_NotFound() throws Exception {
        when(transactionHistoryService.getTransactionById(99L)).thenThrow(new IllegalArgumentException("Not found"));

        mockMvc.perform(get("/api/v1/transaction-history/99")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
