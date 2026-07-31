package com.flashsale.inventory_booking_service.services;

import com.flashsale.inventory_booking_service.advice.exception.ResourceNotFound;
import com.flashsale.inventory_booking_service.entity.Inventory;
import com.flashsale.inventory_booking_service.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public Inventory getInventoryByProductId(UUID productId) {
        log.debug("[InventoryService] Fetching inventory for Product ID: {}", productId);
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFound("Inventory not found for product ID: " + productId));
    }

    @Transactional
    public void addStock(UUID productId, Integer quantity) {
        log.info("[InventoryService] Adding stock. Product ID: {}, Additional Quantity: {}", productId, quantity);
        Inventory inventory = getInventoryByProductId(productId);
        inventory.setAvailableStock(inventory.getAvailableStock() + quantity);
        inventoryRepository.save(inventory);
        log.info("Added {} items to product ID: {}. New total available: {}", quantity, productId, inventory.getAvailableStock());
    }

    @Transactional
    public boolean reserveStock(UUID productId, Integer quantity) {
        log.info("[InventoryService] Attempting atomic stock reservation. Product ID: {}, Requested Qty: {}", productId, quantity);
        int updatedRows = inventoryRepository.reserveStockAtomic(productId, quantity);
        if (updatedRows == 0) {
            log.warn("Failed to reserve {} stock for product ID: {} — Insufficient inventory", quantity, productId);
            return false;
        }
        log.info("Successfully reserved {} stock for product ID: {}", quantity, productId);
        return true;
    }

    @Transactional
    public void releaseStock(UUID productId, Integer quantity) {
        log.info("[InventoryService] Attempting atomic stock reservation. Product ID: {}, Requested Qty: {}", productId, quantity);
        int updatedRows = inventoryRepository.releaseStockAtomic(productId, quantity);
        if (updatedRows == 0) {
            log.error("Failed to release {} stock for product ID: {} — Reserved stock below release quantity", quantity, productId);
        } else {
            log.info("Released {} reserved stock for product ID: {}", quantity, productId);
        }
    }
}