package com.lap.order.repository;

import com.lap.order.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
        SELECT o FROM Order o WHERE
        (:customerName = "" OR EXISTS (
            SELECT c FROM Customer c
            WHERE c.id = o.customerId
            AND LOWER(c.name) LIKE LOWER(CONCAT('%', :customerName, '%'))
        ))
        AND o.createdDate >= COALESCE(:startDate, o.createdDate)
        AND o.createdDate <= COALESCE(:endDate, o.createdDate)
        AND (:status = "" OR o.status = :status)
    """)
    Page<Order> findAllOrdersWithFilters(
            @Param("customerName") String customerName,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") String status,
            Pageable pageable);

}
