package com.rahmat.data_sender.service;

import com.rahmat.data_sender.model.Order;
import com.rahmat.data_sender.repository.OrderRepository;
import com.rahmat.data_sender.enums.OrderStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderEmailJobService orderEmailJobService;
    
    // Buat order baru
    public Order createOrder(Order order) {
        // Validasi
        if (order.getCustomerName() == null || order.getCustomerName().trim().isEmpty()) {
            throw new RuntimeException("Nama customer tidak boleh kosong");
        }
        if (order.getCustomerEmail() == null || order.getCustomerEmail().trim().isEmpty()) {
            throw new RuntimeException("Email customer tidak boleh kosong");
        }
        if (order.getProductName() == null || order.getProductName().trim().isEmpty()) {
            throw new RuntimeException("Nama produk tidak boleh kosong");
        }
        
        // Simpan order
        Order savedOrder = orderRepository.save(order);
        
        // Kirim email konfirmasi order (async)
        try {
            orderEmailJobService.createOrderConfirmationEmailJob(
                savedOrder.getId(), 
                savedOrder.getCustomerEmail()
            );
        } catch (Exception e) {
            System.err.println("Warning: Gagal membuat email job: " + e.getMessage());
        }
        
        return savedOrder;
    }
    
    // Update status order
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus, String notes) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order tidak ditemukan dengan ID: " + orderId));
        
        OrderStatus oldStatus = order.getStatus();
        order.setStatus(newStatus);
        order.setNotes(notes);
        order.setUpdatedAt(LocalDateTime.now());
        
        Order updatedOrder = orderRepository.save(order);
        
        // Kirim email notifikasi status change (async)
        if (!oldStatus.equals(newStatus)) {
            try {
                orderEmailJobService.createOrderStatusEmailJob(
                    updatedOrder.getId(),
                    updatedOrder.getCustomerEmail()
                );
            } catch (Exception e) {
                System.err.println("Warning: Gagal membuat status email job: " + e.getMessage());
            }
        }
        
        return updatedOrder;
    }
    
    // Get semua orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    // Get order by ID
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }
    
    // Get order by order number
    public Optional<Order> getOrderByNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }
    
    // Get orders by status
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }
    
    // Get orders by customer email
    public List<Order> getOrdersByCustomerEmail(String email) {
        return orderRepository.findByCustomerEmailOrderByCreatedAtDesc(email);
    }
    
    // Delete order
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Order tidak ditemukan dengan ID: " + id);
        }
        orderRepository.deleteById(id);
    }
}