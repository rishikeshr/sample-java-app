package com.example.monolith.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    public void sendOrderConfirmation(String orderId, String customerId) {
        logger.info("NotificationService.sendOrderConfirmation - Sending order confirmation for order: {} to customer: {}", 
                orderId, customerId);
        simulateNotificationDelay();
        logger.info("NotificationService.sendOrderConfirmation - Order confirmation sent successfully for order: {}", orderId);
    }

    public void sendPaymentReceipt(String paymentId, String customerId, Double amount) {
        logger.info("NotificationService.sendPaymentReceipt - Sending payment receipt for payment: {} to customer: {} for amount: {}", 
                paymentId, customerId, amount);
        simulateNotificationDelay();
        logger.info("NotificationService.sendPaymentReceipt - Payment receipt sent successfully for payment: {}", paymentId);
    }

    public void notifyInventoryUpdate(String productId, Integer quantity) {
        logger.info("NotificationService.notifyInventoryUpdate - Notifying inventory team about update for product: {} with quantity: {}", 
                productId, quantity);
        simulateNotificationDelay();
        logger.info("NotificationService.notifyInventoryUpdate - Inventory notification sent successfully for product: {}", productId);
    }

    private void simulateNotificationDelay() {
        try {
            TimeUnit.MILLISECONDS.sleep(30);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("NotificationService - Notification delay interrupted", e);
        }
    }
}

