package com.example.monolith.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Repository
public class InventoryRepository {
    private static final Logger logger = LoggerFactory.getLogger(InventoryRepository.class);
    private final Map<String, Integer> inventoryStore = new HashMap<>();

    public InventoryRepository() {
        // Initialize with some sample inventory
        inventoryStore.put("PROD-001", 100);
        inventoryStore.put("PROD-002", 50);
        inventoryStore.put("PROD-003", 200);
    }

    public Integer getStockLevel(String productId) {
        logger.info("InventoryRepository.getStockLevel - Checking stock for product: {}", productId);
        simulateDatabaseDelay();
        Integer stock = inventoryStore.getOrDefault(productId, 0);
        logger.info("InventoryRepository.getStockLevel - Stock level for {}: {}", productId, stock);
        return stock;
    }

    public Boolean reserveItems(String productId, Integer quantity) {
        logger.info("InventoryRepository.reserveItems - Reserving {} units of product: {}", quantity, productId);
        simulateDatabaseDelay();
        Integer currentStock = inventoryStore.getOrDefault(productId, 0);
        if (currentStock >= quantity) {
            inventoryStore.put(productId, currentStock - quantity);
            logger.info("InventoryRepository.reserveItems - Successfully reserved {} units of product: {}", quantity, productId);
            return true;
        } else {
            logger.warn("InventoryRepository.reserveItems - Insufficient stock for product: {}. Available: {}, Requested: {}", 
                    productId, currentStock, quantity);
            return false;
        }
    }

    public void updateStock(String productId, Integer quantity) {
        logger.info("InventoryRepository.updateStock - Updating stock for product: {} by {}", productId, quantity);
        simulateDatabaseDelay();
        Integer currentStock = inventoryStore.getOrDefault(productId, 0);
        inventoryStore.put(productId, currentStock + quantity);
        logger.info("InventoryRepository.updateStock - Stock updated for product: {}. New level: {}", 
                productId, inventoryStore.get(productId));
    }

    private void simulateDatabaseDelay() {
        try {
            TimeUnit.MILLISECONDS.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("InventoryRepository - Database delay interrupted", e);
        }
    }
}

