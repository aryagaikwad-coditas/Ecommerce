package com.example.Ecommerce.repository;

import com.example.Ecommerce.entity.Orders;
import com.example.Ecommerce.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Orders, Long> {
    List<Orders> findByCustomerId(Long customerId);
    List<Orders> findByStatus(OrderStatus status);
    List<Orders> findByOrderDateBetween(LocalDateTime from, LocalDateTime to);
}