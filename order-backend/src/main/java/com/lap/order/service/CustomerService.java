package com.lap.order.service;

import com.lap.order.dto.CustomerRequest;
import com.lap.order.dto.CustomerResponse;

import java.math.BigDecimal;

public interface CustomerService {
    CustomerResponse createCustomer(CustomerRequest request);
    void depositCredit(Long customerId, BigDecimal amount);
    void deductCredit(Long customerId, BigDecimal amount);
    java.util.List<CustomerResponse> getAllCustomers();
}
