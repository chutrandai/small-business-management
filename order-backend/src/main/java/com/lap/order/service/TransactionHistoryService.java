package com.lap.order.service;

import com.lap.order.dto.TransactionHistoryResponse;

import org.springframework.data.domain.Page;

public interface TransactionHistoryService {
    TransactionHistoryResponse getTransactionById(Long id);
    Page<TransactionHistoryResponse> getTransactionsByCustomerId(Long customerId, int page, int size);
}
