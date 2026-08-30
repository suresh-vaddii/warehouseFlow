package com.warehouseflow.service;

import com.warehouseflow.dto.StockMovementRequest;
import com.warehouseflow.entity.Inventory;
import com.warehouseflow.entity.MovementType;
import com.warehouseflow.entity.StockMovement;
import com.warehouseflow.repository.InventoryRepository;
import com.warehouseflow.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.warehouseflow.exception.InventoryNotFoundException;
import com.warehouseflow.exception.InsufficientStockException;
import com.warehouseflow.dto.StockMovementResponse;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.warehouseflow.dto.PageResponse;
import com.warehouseflow.specification.StockMovementSpecification;
import com.warehouseflow.exception.StockMovementNotFoundException;
import com.warehouseflow.dto.StockMovementSummaryResponse;

@Service
public class StockMovementService {

    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;

    public StockMovementService(
            InventoryRepository inventoryRepository,
            StockMovementRepository stockMovementRepository) {

        this.inventoryRepository = inventoryRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional
    public StockMovement createStockMovement(
            StockMovementRequest request) {

        Inventory inventory = inventoryRepository
                .findByWarehouseIdAndProductId(
                        request.getWarehouseId(),
                        request.getProductId()
                )
                .orElseThrow(() ->
                        new InventoryNotFoundException(
                                "Inventory not found for the given warehouse and product"
                        )
                );

        if (request.getType() == MovementType.STOCK_IN) {

            inventory.setQuantity(
                    inventory.getQuantity() + request.getQuantity()
            );

        } else if (request.getType() == MovementType.STOCK_OUT) {

            if (inventory.getQuantity() < request.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock"
                );
            }

            inventory.setQuantity(
                    inventory.getQuantity() - request.getQuantity()
            );
        }

        StockMovement movement = new StockMovement();

        movement.setInventory(inventory);
        movement.setType(request.getType());
        movement.setQuantity(request.getQuantity());
        movement.setReference(request.getReference());
        movement.setCreatedAt(LocalDateTime.now());

        inventoryRepository.save(inventory);

        return stockMovementRepository.save(movement);
    }

    public PageResponse<StockMovementResponse> getAllStockMovements(
            Pageable pageable) {

        Page<StockMovementResponse> page =
                stockMovementRepository
                        .findAll(pageable)
                        .map(this::mapToStockMovementResponse);

        PageResponse<StockMovementResponse> response =
                new PageResponse<>();

        response.setContent(page.getContent());
        response.setPage(page.getNumber());
        response.setSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setLast(page.isLast());

        return response;
    }

    private StockMovementResponse mapToStockMovementResponse(
            StockMovement movement) {

        StockMovementResponse response =
                new StockMovementResponse();

        response.setId(movement.getId());

        Inventory inventory = movement.getInventory();

        response.setWarehouseId(
                inventory.getWarehouse().getId()
        );
        response.setWarehouseCode(
                inventory.getWarehouse().getCode()
        );

        response.setProductId(
                inventory.getProduct().getId()
        );
        response.setProductCode(
                inventory.getProduct().getCode()
        );
        response.setProductName(
                inventory.getProduct().getName()
        );

        response.setType(movement.getType());
        response.setQuantity(movement.getQuantity());
        response.setReference(movement.getReference());
        response.setCreatedAt(movement.getCreatedAt());

        return response;
    }

    public List<StockMovementResponse> getStockMovementsByWarehouse(
            Long warehouseId) {

        return stockMovementRepository
                .findByInventoryWarehouseId(warehouseId)
                .stream()
                .map(this::mapToStockMovementResponse)
                .toList();
    }

    public List<StockMovementResponse> getStockMovementsByProduct(
            Long productId) {

        return stockMovementRepository
                .findByInventoryProductId(productId)
                .stream()
                .map(this::mapToStockMovementResponse)
                .toList();
    }

    public List<StockMovementResponse> getStockMovementsByWarehouseAndProduct(
            Long warehouseId,
            Long productId) {

        return stockMovementRepository
                .findByInventoryWarehouseIdAndInventoryProductId(
                        warehouseId,
                        productId
                )
                .stream()
                .map(this::mapToStockMovementResponse)
                .toList();
    }

    public List<StockMovementResponse> getStockMovementsByType(
            MovementType type) {

        return stockMovementRepository
                .findByType(type)
                .stream()
                .map(this::mapToStockMovementResponse)
                .toList();
    }

    public List<StockMovementResponse> getStockMovementsByDateRange(
            LocalDateTime startDate,
            LocalDateTime endDate) {

        return stockMovementRepository
                .findByCreatedAtBetween(startDate, endDate)
                .stream()
                .map(this::mapToStockMovementResponse)
                .toList();
    }

    public PageResponse<StockMovementResponse> getFilteredStockMovements(
            Long warehouseId,
            Long productId,
            MovementType type,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {

        if (startDate != null
                && endDate != null
                && startDate.isAfter(endDate)) {

            throw new IllegalArgumentException(
                    "Start date must be before or equal to end date"
            );
        }

        Page<StockMovementResponse> page =
                stockMovementRepository
                        .findAll(
                                StockMovementSpecification.withFilters(
                                        warehouseId,
                                        productId,
                                        type,
                                        startDate,
                                        endDate
                                ),
                                pageable
                        )
                        .map(this::mapToStockMovementResponse);

        PageResponse<StockMovementResponse> response =
                new PageResponse<>();

        response.setContent(page.getContent());
        response.setPage(page.getNumber());
        response.setSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        response.setLast(page.isLast());

        return response;
    }

    public StockMovementResponse getStockMovementById(Long id) {

        StockMovement movement =
                stockMovementRepository.findById(id)
                        .orElseThrow(() ->
                                new StockMovementNotFoundException(
                                        "Stock movement not found with ID: " + id
                                )
                        );

        return mapToStockMovementResponse(movement);
    }

    public StockMovementSummaryResponse getStockMovementSummary() {

        Long totalStockInQuantity =
                stockMovementRepository.getTotalQuantityByType(
                        MovementType.STOCK_IN
                );

        Long totalStockOutQuantity =
                stockMovementRepository.getTotalQuantityByType(
                        MovementType.STOCK_OUT
                );

        Long totalMovementCount =
                stockMovementRepository.count();

        StockMovementSummaryResponse response =
                new StockMovementSummaryResponse();

        response.setTotalStockInQuantity(totalStockInQuantity);
        response.setTotalStockOutQuantity(totalStockOutQuantity);
        response.setTotalMovementCount(totalMovementCount);

        return response;
    }
}