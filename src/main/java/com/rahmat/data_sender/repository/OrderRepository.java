package com.rahmat.data_sender.repository;

import com.rahmat.data_sender.model.Order;
import com.rahmat.data_sender.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderNumber(String orderNumber);
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByCustomerEmailOrderByCreatedAtDesc(String customerEmail);
    boolean existsByOrderNumber(String orderNumber);
}