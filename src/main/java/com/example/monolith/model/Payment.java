package com.example.monolith.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Payment {
    private String paymentId;
    private String orderId;
    private String paymentMethod;
    private Double amount;
    private String status;
    private LocalDateTime processedAt;
    private String transactionId;

    public Payment() {
        this.paymentId = UUID.randomUUID().toString();
        this.processedAt = LocalDateTime.now();
        this.status = "PENDING";
    }

    public Payment(String orderId, String paymentMethod, Double amount) {
        this();
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.transactionId = UUID.randomUUID().toString();
    }

    // Getters and Setters
    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
}
