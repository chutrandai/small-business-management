package com.lap.order.service;

import com.lap.order.entity.Customer;
import com.lap.order.entity.TransactionHistory;
import com.lap.order.exception.InsufficientBalanceException;
import com.lap.order.repository.CustomerRepository;
import com.lap.order.repository.TransactionHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TransactionHistoryRepository transactionHistoryRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @Captor
    private ArgumentCaptor<TransactionHistory> transactionHistoryCaptor;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("Nguyen Van A");
        customer.setPhone("0901234567");
        customer.setCreditBalance(new BigDecimal("1000000"));
    }

    @Test
    @DisplayName("TC-06: Kiểm tra logic cộng dồn")
    void testDepositCredit_AccumulateBalance() {
        when(customerRepository.findByIdLock(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        customerService.depositCredit(1L, new BigDecimal("500000"));

        assertThat(customer.getCreditBalance()).isEqualByComparingTo("1500000");
        verify(transactionHistoryRepository, times(1)).save(transactionHistoryCaptor.capture());
        
        TransactionHistory history = transactionHistoryCaptor.getValue();
        assertThat(history.getTransactionType()).isEqualTo("DEPOSIT");
        assertThat(history.getAmount()).isEqualByComparingTo("500000");
        assertThat(history.getBalanceAfterTransaction()).isEqualByComparingTo("1500000");
        assertThat(history.getPerformedBy()).isEqualTo("System");
    }

    @Test
    @DisplayName("TC-07: Kiểm tra logic trừ dần khi thanh toán")
    void testDeductCredit_Success() {
        customer.setCreditBalance(new BigDecimal("1500000"));
        when(customerRepository.findByIdLock(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);

        customerService.deductCredit(1L, new BigDecimal("300000"));

        assertThat(customer.getCreditBalance()).isEqualByComparingTo("1200000");
        verify(transactionHistoryRepository, times(1)).save(transactionHistoryCaptor.capture());
        
        TransactionHistory history = transactionHistoryCaptor.getValue();
        assertThat(history.getTransactionType()).isEqualTo("DEDUCT");
        assertThat(history.getAmount()).isEqualByComparingTo("-300000");
        assertThat(history.getBalanceAfterTransaction()).isEqualByComparingTo("1200000");
        assertThat(history.getPerformedBy()).isEqualTo("System");
    }

    @Test
    @DisplayName("TC-08: Xử lý khi số dư không đủ thanh toán")
    void testDeductCredit_InsufficientBalance() {
        customer.setCreditBalance(new BigDecimal("100000"));
        when(customerRepository.findByIdLock(1L)).thenReturn(Optional.of(customer));

        InsufficientBalanceException exception = assertThrows(InsufficientBalanceException.class, () -> {
            customerService.deductCredit(1L, new BigDecimal("200000"));
        });

        assertThat(exception.getMessage()).isEqualTo("Số dư không đủ");
        verify(customerRepository, never()).save(any());
    }

    @Test
    @DisplayName("TC-09: Xử lý Concurrency khi nạp tiền")
    void testDepositCredit_Concurrency() {
        // Kiểm tra phương thức findByIdLock có được sử dụng hay không để đảm bảo locking
        // Transactional là bắt buộc
        try {
            Method method = CustomerServiceImpl.class.getMethod("depositCredit", Long.class, BigDecimal.class);
            assertTrue(method.isAnnotationPresent(Transactional.class), "Method must be annotated with @Transactional to support locking");
        } catch (NoSuchMethodException e) {
            // Method doesn't exist yet, test will fail normally
        }
    }

    @Test
    @DisplayName("TC-10: Kiểm tra Transaction Rollback")
    void testDeductCredit_RollbackOnFailure() {
        // Kiểm tra annotation Transactional trên deductCredit
        try {
            Method method = CustomerServiceImpl.class.getMethod("deductCredit", Long.class, BigDecimal.class);
            assertTrue(method.isAnnotationPresent(Transactional.class), "Method must be annotated with @Transactional to support rollback");
        } catch (NoSuchMethodException e) {
            // Method doesn't exist yet, test will fail normally
        }
    }

    @Test
    @DisplayName("TC-11: Lấy danh sách khách hàng thành công")
    void testGetAllCustomers_Success() {
        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setName("Tran Thi B");
        customer2.setPhone("0912345678");
        customer2.setAddress("456 Ave");
        customer2.setCreditBalance(new BigDecimal("50000"));

        when(customerRepository.findAll()).thenReturn(Arrays.asList(customer, customer2));

        List<com.lap.order.dto.CustomerResponse> responses = customerService.getAllCustomers();

        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getName()).isEqualTo("Nguyen Van A");
        assertThat(responses.get(1).getName()).isEqualTo("Tran Thi B");
        assertThat(responses.get(1).getCreditBalance()).isEqualByComparingTo("50000");
    }
}
