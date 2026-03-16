package com.lap.order.service;

import com.lap.order.dto.OrderItemRequest;
import com.lap.order.dto.OrderItemResponse;
import com.lap.order.dto.OrderRequest;
import com.lap.order.dto.OrderResponse;
import com.lap.order.dto.BulkPaymentRequest;
import com.lap.order.entity.Order;
import com.lap.order.entity.OrderItem;
import com.lap.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerService customerService;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        Order order = new Order();
        order.setCustomerId(request.getCustomerId());
        order.setCreatedDate(request.getCreatedDate());
        order.setStatus("Unpaid");

        List<OrderItem> items = request.getItems().stream().map(itemReq -> {
            OrderItem item = new OrderItem();
            item.setProductName(itemReq.getProductName());
            item.setQuantity(itemReq.getQuantity());
            item.setUnitPrice(itemReq.getUnitPrice());
            item.setItemTotal(calculateItemTotal(itemReq));
            item.setOrder(order);
            return item;
        }).collect(Collectors.toList());

        order.setItems(items);
        order.setTotalAmount(calculateOrderTotal(request));

        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    public BigDecimal calculateItemTotal(OrderItemRequest itemReq) {
        if (itemReq.getQuantity() == null || itemReq.getUnitPrice() == null) {
            return BigDecimal.ZERO;
        }
        return itemReq.getUnitPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
    }

    public BigDecimal calculateOrderTotal(OrderRequest request) {
        if (request.getItems() == null) return BigDecimal.ZERO;
        return request.getItems().stream()
                .map(this::calculateItemTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrders(String customerName, LocalDate startDate, LocalDate endDate, String status, Pageable pageable) {
        return orderRepository.findAllOrdersWithFilters(customerName, startDate, endDate, status, pageable)
                .map(this::mapToResponse);
    }

    private OrderResponse mapToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setCustomerId(order.getCustomerId());
        response.setCustomerName(order.getCustomer() != null ? order.getCustomer().getName() : "");
        response.setCreatedDate(order.getCreatedDate());
        response.setStatus(order.getStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setCreatedAt(order.getCreatedAt());

        if (order.getItems() != null) {
            response.setItems(order.getItems().stream().map(item -> {
                OrderItemResponse itemResp = new OrderItemResponse();
                itemResp.setId(item.getId());
                itemResp.setProductName(item.getProductName());
                itemResp.setQuantity(item.getQuantity());
                itemResp.setUnitPrice(item.getUnitPrice());
                itemResp.setItemTotal(item.getItemTotal());
                return itemResp;
            }).collect(Collectors.toList()));
        }
        return response;
    }

    @Transactional
    public void bulkPay(BulkPaymentRequest request) {
        List<Order> orders = orderRepository.findAllById(request.getOrderIds());

        for (Order order : orders) {
            if ("Paid".equals(order.getStatus())) {
                throw new IllegalArgumentException("Đơn hàng đã được thanh toán");
            }
        }

        if ("CREDIT".equals(request.getPaymentMethod())) {
            Map<Long, BigDecimal> customerTotals = new HashMap<>();
            for (Order order : orders) {
                Long cid = order.getCustomerId();
                customerTotals.put(cid, customerTotals.getOrDefault(cid, BigDecimal.ZERO).add(order.getTotalAmount()));
            }

            for (Map.Entry<Long, BigDecimal> entry : customerTotals.entrySet()) {
                customerService.deductCredit(entry.getKey(), entry.getValue());
            }
        }

        for (Order order : orders) {
            order.setStatus("Paid");
        }

        orderRepository.saveAll(orders);
    }
}
