package com.lap.order.controller;

import com.lap.order.dto.CustomerDepositRequest;
import com.lap.order.dto.CustomerRequest;
import com.lap.order.dto.CustomerResponse;
import com.lap.order.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.createCustomer(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<Void> depositCredit(@PathVariable Long id, @Valid @RequestBody CustomerDepositRequest request) {
        customerService.depositCredit(id, request.getAmount());
        return ResponseEntity.ok().build();
    }
    @GetMapping
    public ResponseEntity<java.util.List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }
}
