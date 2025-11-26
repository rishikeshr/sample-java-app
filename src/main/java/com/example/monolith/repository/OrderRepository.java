package com.example.monolith.repository;

import com.example.monolith.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Repository
public class OrderRepository {
    private static final Logger logger = LoggerFactory.getLogger(OrderRepository.class);
    private final Map<String, Order> orderStore = new HashMap<>();

    public Order save(Order order) {
        logger.info("OrderRepository.save - Persisting order: {}", order.getOrderId());
        simulateDatabaseDelay();
        orderStore.put(order.getOrderId(), order);
        logger.info("OrderRepository.save - Order persisted successfully: {}", order.getOrderId());
        return order;
    }

    public Order findById(String orderId) {
        logger.info("OrderRepository.findById - Retrieving order: {}", orderId);
        simulateDatabaseDelay();
        Order order = orderStore.get(orderId);
        if (order != null) {
            logger.info("OrderRepository.findById - Order found: {}", orderId);
        } else {
            logger.warn("OrderRepository.findById - Order not found: {}", orderId);
        }
        return order;
    }

    public Order update(Order order) {
        logger.info("OrderRepository.update - Updating order: {}", order.getOrderId());
        simulateDatabaseDelay();
        orderStore.put(order.getOrderId(), order);
        logger.info("OrderRepository.update - Order updated successfully: {}", order.getOrderId());
        return order;
    }

    private void simulateDatabaseDelay() {
        try {
            TimeUnit.MILLISECONDS.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("OrderRepository - Database delay interrupted", e);
        }
    }
}
