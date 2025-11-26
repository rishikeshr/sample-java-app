package com.example.monolith.model;

public class OrderRequest {
    private String customerId;
    private String productId;
    private Integer quantity;
    private String paymentMethod;

    public OrderRequest() {
    }

    public OrderRequest(String customerId, String productId, Integer quantity, String paymentMethod) {
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.paymentMethod = paymentMethod;
    }

    // Getters and Setters
    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}

