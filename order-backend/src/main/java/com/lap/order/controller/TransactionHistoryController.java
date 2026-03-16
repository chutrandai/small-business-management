package com.lap.order.controller;

import com.lap.order.dto.TransactionHistoryResponse;
import com.lap.order.service.TransactionHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transaction-history")
@RequiredArgsConstructor
public class TransactionHistoryController {

    private final TransactionHistoryService transactionHistoryService;

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<Page<TransactionHistoryResponse>> getTransactionsByCustomer(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(transactionHistoryService.getTransactionsByCustomerId(customerId, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionHistoryResponse> getTransactionById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionHistoryService.getTransactionById(id));
    }
}
