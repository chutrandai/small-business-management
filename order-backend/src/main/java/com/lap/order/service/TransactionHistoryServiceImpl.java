package com.lap.order.service;

import com.lap.order.dto.TransactionHistoryResponse;
import com.lap.order.entity.TransactionHistory;
import com.lap.order.repository.TransactionHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionHistoryServiceImpl implements TransactionHistoryService {

    private final TransactionHistoryRepository transactionHistoryRepository;
    @Override
    public Page<TransactionHistoryResponse> getTransactionsByCustomerId(Long customerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TransactionHistory> transactionPage = transactionHistoryRepository.findByCustomerIdOrderByCreatedAtDesc(customerId, pageable);
        
        return transactionPage.map(history -> new TransactionHistoryResponse(
                history.getId(),
                history.getCustomerId(),
                history.getAmount(),
                history.getTransactionType(),
                history.getBalanceAfterTransaction(),
                history.getPerformedBy(),
                history.getCreatedAt()
        ));
    }

    @Override
    public TransactionHistoryResponse getTransactionById(Long id) {
        TransactionHistory history = transactionHistoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Not found"));
        
        return new TransactionHistoryResponse(
                history.getId(),
                history.getCustomerId(),
                history.getAmount(),
                history.getTransactionType(),
                history.getBalanceAfterTransaction(),
                history.getPerformedBy(),
                history.getCreatedAt()
        );
    }
}
