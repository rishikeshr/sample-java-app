package com.example.monolith.service;

import com.example.monolith.model.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class PaymentService {
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    
    private final InventoryService inventoryService;

    @Autowired
    public PaymentService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public Payment processPayment(String orderId, String paymentMethod, Double amount, String productId, Integer quantity) {
        logger.info("PaymentService.processPayment - Processing payment for order: {} with method: {} for amount: {}", 
                orderId, paymentMethod, amount);
        
        validatePaymentMethod(paymentMethod);
        Payment payment = authorizePayment(orderId, paymentMethod, amount);
        
        // After payment is authorized, check inventory (nested call to level 3)
        Boolean inventoryAvailable = inventoryService.checkInventory(productId, quantity);
        
        if (!inventoryAvailable) {
            logger.error("PaymentService.processPayment - Inventory check failed for order: {}", orderId);
            payment.setStatus("FAILED");
            throw new RuntimeException("Inventory unavailable for order: " + orderId);
        }
        
        payment.setStatus("COMPLETED");
        logger.info("PaymentService.processPayment - Payment processed successfully for order: {}", orderId);
        
        return payment;
    }

    public void validatePaymentMethod(String paymentMethod) {
        logger.info("PaymentService.validatePaymentMethod - Validating payment method: {}", paymentMethod);
        simulateProcessingDelay();
        
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be empty");
        }
        
        String[] validMethods = {"CREDIT_CARD", "DEBIT_CARD", "PAYPAL", "BANK_TRANSFER"};
        boolean isValid = false;
        for (String method : validMethods) {
            if (method.equalsIgnoreCase(paymentMethod)) {
                isValid = true;
                break;
            }
        }
        
        if (!isValid) {
            throw new IllegalArgumentException("Invalid payment method: " + paymentMethod);
        }
        
        logger.info("PaymentService.validatePaymentMethod - Payment method validated successfully: {}", paymentMethod);
    }

    public Payment authorizePayment(String orderId, String paymentMethod, Double amount) {
        logger.info("PaymentService.authorizePayment - Authorizing payment for order: {} with amount: {}", orderId, amount);
        simulateProcessingDelay();
        
        Payment payment = new Payment(orderId, paymentMethod, amount);
        
        // Simulate payment authorization
        if (amount > 0 && amount <= 10000) {
            payment.setStatus("AUTHORIZED");
            logger.info("PaymentService.authorizePayment - Payment authorized successfully for order: {}", orderId);
        } else {
            payment.setStatus("DECLINED");
            logger.warn("PaymentService.authorizePayment - Payment declined for order: {} due to amount: {}", orderId, amount);
            throw new RuntimeException("Payment authorization failed for order: " + orderId);
        }
        
        return payment;
    }

    private void simulateProcessingDelay() {
        try {
            TimeUnit.MILLISECONDS.sleep(60);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("PaymentService - Processing delay interrupted", e);
        }
    }
}

