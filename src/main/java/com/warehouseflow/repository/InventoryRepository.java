package com.warehouseflow.repository;

import com.warehouseflow.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByWarehouseIdAndProductId(
            Long warehouseId,
            Long productId
    );
}