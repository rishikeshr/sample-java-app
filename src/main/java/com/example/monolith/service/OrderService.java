package com.example.monolith.service;

import com.example.monolith.model.Order;
import com.example.monolith.model.Payment;
import com.example.monolith.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    private final OrderRepository orderRepository;
    private final PaymentService paymentService;

    @Autowired
    public OrderService(OrderRepository orderRepository, PaymentService paymentService) {
        this.orderRepository = orderRepository;
        this.paymentService = paymentService;
    }

    public Order processOrder(String customerId, String productId, Integer quantity, String paymentMethod) {
        logger.info("OrderService.processOrder - Processing order for customer: {} product: {} quantity: {}", 
                customerId, productId, quantity);
        
        Order order = new Order(customerId, productId, quantity, paymentMethod);
        
        validateOrder(order);
        Double totalAmount = calculateTotal(productId, quantity);
        order.setTotalAmount(totalAmount);
        
        // Save order initially
        order = orderRepository.save(order);
        
        try {
            // Process payment (nested call to level 2)
            Payment payment = paymentService.processPayment(
                    order.getOrderId(), 
                    paymentMethod, 
                    totalAmount,
                    productId,
                    quantity
            );
            
            order.setStatus("COMPLETED");
            logger.info("OrderService.processOrder - Order processed successfully: {}", order.getOrderId());
        } catch (Exception e) {
            order.setStatus("FAILED");
            logger.error("OrderService.processOrder - Order processing failed: {}", order.getOrderId(), e);
            throw e;
        } finally {
            order = orderRepository.update(order);
        }
        
        return order;
    }

    public void validateOrder(Order order) {
        logger.info("OrderService.validateOrder - Validating order for customer: {}", order.getCustomerId());
        simulateProcessingDelay();
        
        if (order.getCustomerId() == null || order.getCustomerId().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be empty");
        }
        
        if (order.getProductId() == null || order.getProductId().trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be empty");
        }
        
        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        
        logger.info("OrderService.validateOrder - Order validation successful");
    }

    public Double calculateTotal(String productId, Integer quantity) {
        logger.info("OrderService.calculateTotal - Calculating total for product: {} quantity: {}", productId, quantity);
        simulateProcessingDelay();
        
        // Simple pricing logic - in real app, this would fetch from product catalog
        Double unitPrice = getProductPrice(productId);
        Double total = unitPrice * quantity;
        
        logger.info("OrderService.calculateTotal - Total calculated: {} for product: {}", total, productId);
        return total;
    }

    private Double getProductPrice(String productId) {
        // Simulate product price lookup
        simulateProcessingDelay();
        return 99.99; // Default price
    }

    private void simulateProcessingDelay() {
        try {
            TimeUnit.MILLISECONDS.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("OrderService - Processing delay interrupted", e);
        }
    }
}

