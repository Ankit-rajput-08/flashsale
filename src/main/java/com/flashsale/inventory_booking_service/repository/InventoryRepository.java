package com.flashsale.inventory_booking_service.repository;

import com.flashsale.inventory_booking_service.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    Optional<Inventory> findByProductId(UUID productId);

    @Modifying
    @Query("""
        UPDATE Inventory i 
        SET i.availableStock = i.availableStock - :qty, 
            i.reservedStock = i.reservedStock + :qty,
            i.version = i.version + 1
        WHERE i.product.id = :productId 
          AND i.availableStock >= :qty
    """)
    int reserveStockAtomic(@Param("productId") UUID productId, @Param("qty") Integer qty);

    @Modifying
    @Query("""
        UPDATE Inventory i 
        SET i.reservedStock = i.reservedStock - :qty, 
            i.availableStock = i.availableStock + :qty,
            i.version = i.version + 1
        WHERE i.product.id = :productId 
          AND i.reservedStock >= :qty
    """)
    int releaseStockAtomic(@Param("productId") UUID productId, @Param("qty") Integer qty);
}