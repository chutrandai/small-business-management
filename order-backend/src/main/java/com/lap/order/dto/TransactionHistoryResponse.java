package com.lap.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionHistoryResponse {
    private Long id;
    private Long customerId;
    private BigDecimal amount;
    private String transactionType;
    private BigDecimal balanceAfterTransaction;
    private String performedBy;
    private LocalDateTime createdAt;
}
