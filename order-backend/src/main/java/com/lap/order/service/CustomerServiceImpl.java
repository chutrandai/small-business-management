package com.lap.order.service;

import com.lap.order.dto.CustomerRequest;
import com.lap.order.dto.CustomerResponse;
import com.lap.order.entity.Customer;
import com.lap.order.entity.TransactionHistory;
import com.lap.order.exception.DuplicatePhoneException;
import com.lap.order.exception.InsufficientBalanceException;
import com.lap.order.repository.CustomerRepository;
import com.lap.order.repository.TransactionHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;

    @Override
    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        if (customerRepository.existsByPhone(request.getPhone())) {
            throw new DuplicatePhoneException("Số điện thoại đã tồn tại");
        }

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setCreditBalance(BigDecimal.ZERO);

        Customer savedCustomer = customerRepository.save(customer);

        return mapToResponse(savedCustomer);
    }

    @Override
    @Transactional
    public void depositCredit(Long customerId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền không hợp lệ");
        }

        Customer customer = customerRepository.findByIdLock(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng"));

        customer.setCreditBalance(customer.getCreditBalance().add(amount));
        customerRepository.save(customer);

        TransactionHistory history = new TransactionHistory();
        history.setCustomerId(customerId);
        history.setAmount(amount);
        history.setTransactionType("DEPOSIT");
        history.setBalanceAfterTransaction(customer.getCreditBalance());
        history.setPerformedBy("System");
        transactionHistoryRepository.save(history);
    }

    @Override
    @Transactional
    public void deductCredit(Long customerId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền không hợp lệ");
        }

        Customer customer = customerRepository.findByIdLock(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng"));

        if (customer.getCreditBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Số dư không đủ");
        }

        customer.setCreditBalance(customer.getCreditBalance().subtract(amount));
        customerRepository.save(customer);

        TransactionHistory history = new TransactionHistory();
        history.setCustomerId(customerId);
        history.setAmount(amount.negate()); // Lưu số âm thể hiện việc trừ tiền
        history.setTransactionType("DEDUCT");
        history.setBalanceAfterTransaction(customer.getCreditBalance());
        history.setPerformedBy("System");
        transactionHistoryRepository.save(history);
    }

    private CustomerResponse mapToResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getCreditBalance()
        );
    }
    @Override
    public java.util.List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }
}
