
package com.fulfillment.inventory_service.repository;

import com.fulfillment.inventory_service.entity.Inventory;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository
        extends JpaRepository<Inventory, Long> {

    // Find inventory using SKU
    Optional<Inventory> findBySku(String sku);

    // Lock inventory row during reservation
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i WHERE i.sku = :sku")
    Optional<Inventory> findBySkuForUpdate(
            @Param("sku") String sku
    );

    // Add stock during replenishment
    @Modifying(
            clearAutomatically = true,
            flushAutomatically = true
    )
    @Query("""
            UPDATE Inventory i
            SET i.availableQuantity = i.availableQuantity + :quantity
            WHERE i.sku = :sku
            """)
    int addStock(
            @Param("sku") String sku,
            @Param("quantity") int quantity
    );

    // Deduct stock during reservation
    @Modifying(
            clearAutomatically = true,
            flushAutomatically = true
    )
    @Query("""
            UPDATE Inventory i
            SET i.availableQuantity = i.availableQuantity - :quantity
            WHERE i.sku = :sku
            AND i.availableQuantity >= :quantity
            """)
    int deductStock(
            @Param("sku") String sku,
            @Param("quantity") int quantity
    );
}
