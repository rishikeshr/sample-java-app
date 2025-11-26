package com.example.monolith.controller;

import com.example.monolith.model.Order;
import com.example.monolith.service.OrderService;
import com.example.monolith.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    
    private final OrderService orderService;
    private final OrderRepository orderRepository;

    @Autowired
    public OrderController(OrderService orderService, OrderRepository orderRepository) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody Map<String, Object> request) {
        logger.info("OrderController.createOrder - Received order request with parameters: {}", request);
        
        try {
            String customerId = (String) request.get("customerId");
            String productId = (String) request.get("productId");
            Integer quantity = request.get("quantity") != null ? 
                    Integer.valueOf(request.get("quantity").toString()) : null;
            String paymentMethod = (String) request.get("paymentMethod");
            
            // Validate required parameters
            if (customerId == null || productId == null || quantity == null || paymentMethod == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Missing required parameters");
                errorResponse.put("message", "customerId, productId, quantity, and paymentMethod are required");
                return ResponseEntity.badRequest().body(errorResponse);
            }
            
            // Process order (entry point to nested service calls)
            Order order = orderService.processOrder(customerId, productId, quantity, paymentMethod);
            
            Map<String, Object> response = new HashMap<>();
            response.put("orderId", order.getOrderId());
            response.put("status", order.getStatus());
            response.put("totalAmount", order.getTotalAmount());
            response.put("message", "Order created successfully");
            
            logger.info("OrderController.createOrder - Order created successfully: {}", order.getOrderId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            logger.error("OrderController.createOrder - Validation error", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Validation failed");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
            
        } catch (Exception e) {
            logger.error("OrderController.createOrder - Error processing order", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Order processing failed");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrder(@PathVariable String orderId) {
        logger.info("OrderController.getOrder - Retrieving order: {}", orderId);
        
        Order order = orderRepository.findById(orderId);
        
        if (order == null) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Order not found");
            errorResponse.put("message", "Order with ID " + orderId + " does not exist");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("orderId", order.getOrderId());
        response.put("customerId", order.getCustomerId());
        response.put("productId", order.getProductId());
        response.put("quantity", order.getQuantity());
        response.put("totalAmount", order.getTotalAmount());
        response.put("status", order.getStatus());
        response.put("paymentMethod", order.getPaymentMethod());
        response.put("createdAt", order.getCreatedAt());
        
        logger.info("OrderController.getOrder - Order retrieved successfully: {}", orderId);
        return ResponseEntity.ok(response);
    }
}

