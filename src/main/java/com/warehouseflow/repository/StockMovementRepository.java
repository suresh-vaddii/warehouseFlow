package com.warehouseflow.repository;

import com.warehouseflow.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import com.warehouseflow.entity.MovementType;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

public interface StockMovementRepository
        extends JpaRepository<StockMovement, Long>,
        JpaSpecificationExecutor<StockMovement> {
    List<StockMovement> findByInventoryWarehouseId(Long warehouseId);
    List<StockMovement> findByInventoryProductId(Long productId);
    List<StockMovement> findByInventoryWarehouseIdAndInventoryProductId(
            Long warehouseId,
            Long productId
    );
    List<StockMovement> findByType(MovementType type);
    List<StockMovement> findByCreatedAtBetween(
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    @Query("""
        SELECT COALESCE(SUM(s.quantity), 0)
        FROM StockMovement s
        WHERE s.type = :type
        """)
    Long getTotalQuantityByType(
            @org.springframework.data.repository.query.Param("type")
            MovementType type
    );
    long count();
}