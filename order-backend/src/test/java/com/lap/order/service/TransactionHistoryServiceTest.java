package com.lap.order.service;

import com.lap.order.dto.TransactionHistoryResponse;
import com.lap.order.entity.TransactionHistory;
import com.lap.order.repository.TransactionHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionHistoryServiceTest {

    @Mock
    private TransactionHistoryRepository transactionHistoryRepository;

    @InjectMocks
    private TransactionHistoryServiceImpl transactionHistoryService;

    private TransactionHistory transactionHistory;

    @BeforeEach
    void setUp() {
        transactionHistory = new TransactionHistory();
        transactionHistory.setId(1L);
        transactionHistory.setCustomerId(1L);
        transactionHistory.setAmount(new BigDecimal("500000"));
        transactionHistory.setTransactionType("DEPOSIT");
        transactionHistory.setBalanceAfterTransaction(new BigDecimal("1500000"));
        transactionHistory.setPerformedBy("System");
        transactionHistory.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("TC-HIS-03: Xem chi tiết bản ghi giao dịch thành công")
    void testGetTransactionById_Success() {
        when(transactionHistoryRepository.findById(1L)).thenReturn(Optional.of(transactionHistory));

        TransactionHistoryResponse response = transactionHistoryService.getTransactionById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getCustomerId()).isEqualTo(1L);
        assertThat(response.getAmount()).isEqualByComparingTo("500000");
        assertThat(response.getTransactionType()).isEqualTo("DEPOSIT");
        assertThat(response.getBalanceAfterTransaction()).isEqualByComparingTo("1500000");
        assertThat(response.getPerformedBy()).isEqualTo("System");
    }

    @Test
    @DisplayName("Xem chi tiết bản ghi giao dịch không tồn tại (Not Found)")
    void testGetTransactionById_NotFound() {
        when(transactionHistoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            transactionHistoryService.getTransactionById(99L);
        });
    }
}
