package com.example.monolith.service;

import com.example.monolith.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class InventoryService {
    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);
    
    private final InventoryRepository inventoryRepository;
    private final NotificationService notificationService;

    @Autowired
    public InventoryService(InventoryRepository inventoryRepository, NotificationService notificationService) {
        this.inventoryRepository = inventoryRepository;
        this.notificationService = notificationService;
    }

    public Boolean checkInventory(String productId, Integer quantity) {
        logger.info("InventoryService.checkInventory - Checking inventory for product: {} with quantity: {}", productId, quantity);
        
        Integer availableStock = inventoryRepository.getStockLevel(productId);
        Boolean hasStock = availableStock >= quantity;
        
        if (hasStock) {
            logger.info("InventoryService.checkInventory - Sufficient stock available for product: {}", productId);
            reserveItems(productId, quantity);
        } else {
            logger.warn("InventoryService.checkInventory - Insufficient stock for product: {}. Available: {}, Required: {}", 
                    productId, availableStock, quantity);
        }
        
        return hasStock;
    }

    public Boolean reserveItems(String productId, Integer quantity) {
        logger.info("InventoryService.reserveItems - Reserving items for product: {} with quantity: {}", productId, quantity);
        
        Boolean reserved = inventoryRepository.reserveItems(productId, quantity);
        
        if (reserved) {
            updateStock(productId, quantity);
            notificationService.notifyInventoryUpdate(productId, quantity);
        }
        
        return reserved;
    }

    public void updateStock(String productId, Integer quantity) {
        logger.info("InventoryService.updateStock - Updating stock for product: {} with quantity change: {}", productId, quantity);
        simulateProcessingDelay();
        inventoryRepository.updateStock(productId, -quantity);
        logger.info("InventoryService.updateStock - Stock updated successfully for product: {}", productId);
    }

    private void simulateProcessingDelay() {
        try {
            TimeUnit.MILLISECONDS.sleep(40);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("InventoryService - Processing delay interrupted", e);
        }
    }
}

