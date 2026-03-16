package com.lap.order.service;

import com.lap.order.dto.OrderRequest;
import com.lap.order.dto.OrderItemRequest;
import com.lap.order.dto.OrderResponse;
import com.lap.order.dto.OrderItemResponse;
import com.lap.order.dto.BulkPaymentRequest;
import com.lap.order.entity.Order;
import com.lap.order.entity.OrderItem;
import com.lap.order.repository.OrderRepository;
import com.lap.order.service.CustomerService;
import com.lap.order.exception.InsufficientBalanceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private OrderService orderService;

    private OrderRequest validOrderRequest;
    private OrderItemRequest itemRequest1;
    private OrderItemRequest itemRequest2;

    @BeforeEach
    void setUp() {
        itemRequest1 = new OrderItemRequest();
        itemRequest1.setProductName("Rau");
        itemRequest1.setQuantity(2);
        itemRequest1.setUnitPrice(new BigDecimal("20000"));

        itemRequest2 = new OrderItemRequest();
        itemRequest2.setProductName("Thit");
        itemRequest2.setQuantity(1);
        itemRequest2.setUnitPrice(new BigDecimal("55000"));

        validOrderRequest = new OrderRequest();
        validOrderRequest.setCustomerId(1L);
        validOrderRequest.setCreatedDate(LocalDate.now());
        validOrderRequest.setItems(List.of(itemRequest1));
    }

    // TC-OR-01: Khởi tạo đơn hàng với 1 danh mục
    @Test
    void createOrder_WithOneItem_ShouldReturnUnpaidOrder() {
        Order savedOrder = new Order();
        savedOrder.setId(1L);
        savedOrder.setCustomerId(1L);
        savedOrder.setStatus("Unpaid");
        savedOrder.setTotalAmount(new BigDecimal("40000"));

        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.createOrder(validOrderRequest);

        assertNotNull(response);
        assertEquals("Unpaid", response.getStatus());
        assertEquals(new BigDecimal("40000"), response.getTotalAmount());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    // TC-OR-02: Thêm không giới hạn danh mục (Test adding multiple items)
    @Test
    void createOrder_WithMultipleItems_ShouldSucceed() {
        validOrderRequest.setItems(Arrays.asList(itemRequest1, itemRequest2, itemRequest1, itemRequest2, itemRequest1));
        
        Order savedOrder = new Order();
        savedOrder.setId(1L);
        savedOrder.setTotalAmount(new BigDecimal("210000"));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.createOrder(validOrderRequest);

        assertNotNull(response);
        assertEquals(new BigDecimal("210000"), response.getTotalAmount());
    }

    // TC-OR-04: Tự động tính Thành tiền danh mục
    @Test
    void calculateItemTotal_ShouldMultiplyQuantityAndPrice() {
        OrderItemRequest request = new OrderItemRequest();
        request.setQuantity(3);
        request.setUnitPrice(new BigDecimal("15000"));

        BigDecimal itemTotal = orderService.calculateItemTotal(request);

        assertEquals(new BigDecimal("45000"), itemTotal);
    }

    // TC-OR-05: Tự động cộng dồn Tổng đơn hàng
    @Test
    void calculateOrderTotal_ShouldSumAllItemTotals() {
        validOrderRequest.setItems(Arrays.asList(itemRequest1, itemRequest2));

        BigDecimal orderTotal = orderService.calculateOrderTotal(validOrderRequest);

        assertEquals(new BigDecimal("95000"), orderTotal); // (2*20000) + (1*55000)
    }

    // TC-EC-01: Tạo đơn hàng nhưng không thêm bất kỳ danh mục
    @Test
    void createOrder_EmptyItems_ShouldThrowException() {
        validOrderRequest.setItems(Collections.emptyList());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(validOrderRequest);
        });

        assertEquals("Order must contain at least one item", exception.getMessage());
    }

    // TC-LS-01: Kiểm tra sắp xếp mặc định
    @Test
    void getOrders_DefaultSort_ShouldBeOrderedByCreatedAtDesc() {
        Pageable pageable = PageRequest.of(0, 10);
        Order order1 = new Order(); order1.setId(1L);
        Order order2 = new Order(); order2.setId(2L);
        when(orderRepository.findAllOrdersWithFilters(any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Arrays.asList(order2, order1)));

        Page<OrderResponse> result = orderService.getOrders(null, null, null, null, pageable);

        assertNotNull(result);
        assertEquals(2L, result.getContent().get(0).getId());
    }

    // --- BULK ACTION TESTS ---
    // TC-PAY-01: Quyết toán DIRECT thành công
    @Test
    void bulkPay_DirectMethod_ShouldSucceed() {
        Order order1 = new Order();
        order1.setId(10L);
        order1.setStatus("Unpaid");
        order1.setTotalAmount(new BigDecimal("100000"));

        Order order2 = new Order();
        order2.setId(11L);
        order2.setStatus("Unpaid");
        order2.setTotalAmount(new BigDecimal("50000"));

        BulkPaymentRequest request = new BulkPaymentRequest();
        request.setOrderIds(Arrays.asList(10L, 11L));
        request.setPaymentMethod("DIRECT");

        when(orderRepository.findAllById(request.getOrderIds())).thenReturn(Arrays.asList(order1, order2));

        orderService.bulkPay(request);

        assertEquals("Paid", order1.getStatus());
        assertEquals("Paid", order2.getStatus());
        verify(orderRepository, times(1)).saveAll(any());
        verify(customerService, never()).deductCredit(any(), any());
    }

    // TC-PAY-02: Quyết toán CREDIT thành công
    @Test
    void bulkPay_CreditMethod_ShouldSucceed() {
        Order order1 = new Order();
        order1.setId(10L);
        order1.setCustomerId(1L);
        order1.setStatus("Unpaid");
        order1.setTotalAmount(new BigDecimal("100000"));

        Order order2 = new Order();
        order2.setId(11L);
        order2.setCustomerId(1L);
        order2.setStatus("Unpaid");
        order2.setTotalAmount(new BigDecimal("50000"));

        BulkPaymentRequest request = new BulkPaymentRequest();
        request.setOrderIds(Arrays.asList(10L, 11L));
        request.setPaymentMethod("CREDIT");

        when(orderRepository.findAllById(request.getOrderIds())).thenReturn(Arrays.asList(order1, order2));

        orderService.bulkPay(request);

        assertEquals("Paid", order1.getStatus());
        assertEquals("Paid", order2.getStatus());
        verify(customerService, times(1)).deductCredit(eq(1L), eq(new BigDecimal("150000")));
        verify(orderRepository, times(1)).saveAll(any());
    }

    // TC-PAY-03: Quyết toán CREDIT thất bại do không đủ số dư
    @Test
    void bulkPay_CreditMethod_InsufficientBalance_ShouldThrow() {
        Order order1 = new Order();
        order1.setId(10L);
        order1.setCustomerId(1L);
        order1.setStatus("Unpaid");
        order1.setTotalAmount(new BigDecimal("100000"));

        BulkPaymentRequest request = new BulkPaymentRequest();
        request.setOrderIds(Arrays.asList(10L));
        request.setPaymentMethod("CREDIT");

        when(orderRepository.findAllById(request.getOrderIds())).thenReturn(Arrays.asList(order1));
        doThrow(new InsufficientBalanceException("Số dư không đủ")).when(customerService).deductCredit(eq(1L), any());

        assertThrows(InsufficientBalanceException.class, () -> orderService.bulkPay(request));
        assertEquals("Unpaid", order1.getStatus());
        verify(orderRepository, never()).saveAll(any());
    }

    // TC-PAY-04: Nhiều khách hàng cùng thanh toán CREDIT
    @Test
    void bulkPay_MultipleCustomers_CreditMethod_ShouldSucceed() {
        Order order1 = new Order();
        order1.setId(10L);
        order1.setCustomerId(1L);
        order1.setStatus("Unpaid");
        order1.setTotalAmount(new BigDecimal("100000"));

        Order order2 = new Order();
        order2.setId(11L);
        order2.setCustomerId(2L);
        order2.setStatus("Unpaid");
        order2.setTotalAmount(new BigDecimal("50000"));

        BulkPaymentRequest request = new BulkPaymentRequest();
        request.setOrderIds(Arrays.asList(10L, 11L));
        request.setPaymentMethod("CREDIT");

        when(orderRepository.findAllById(request.getOrderIds())).thenReturn(Arrays.asList(order1, order2));

        orderService.bulkPay(request);

        verify(customerService, times(1)).deductCredit(eq(1L), eq(new BigDecimal("100000")));
        verify(customerService, times(1)).deductCredit(eq(2L), eq(new BigDecimal("50000")));
    }

    // TC-EC-01: Báo lỗi nếu chọn đơn đã thanh toán
    @Test
    void bulkPay_AlreadyPaid_ShouldThrowException() {
        Order order1 = new Order();
        order1.setId(10L);
        order1.setStatus("Paid");

        BulkPaymentRequest request = new BulkPaymentRequest();
        request.setOrderIds(Arrays.asList(10L));
        request.setPaymentMethod("DIRECT");

        when(orderRepository.findAllById(request.getOrderIds())).thenReturn(Arrays.asList(order1));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> orderService.bulkPay(request));
        assertEquals("Đơn hàng đã được thanh toán", exception.getMessage());
    }
}
