package com.warehouseflow.controller;

import com.warehouseflow.dto.StockMovementRequest;
import com.warehouseflow.entity.StockMovement;
import com.warehouseflow.service.StockMovementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.warehouseflow.dto.StockMovementResponse;
import org.springframework.web.bind.annotation.RequestParam;
import com.warehouseflow.entity.MovementType;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.warehouseflow.dto.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import static com.warehouseflow.util.PaginationConstants.*;
import com.warehouseflow.util.PaginationUtils;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import com.warehouseflow.dto.StockMovementSummaryResponse;

@RestController
@RequestMapping("/api/stock-movements")
@Validated
public class StockMovementController {

    private final StockMovementService stockMovementService;

    public StockMovementController(
            StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @PostMapping
    public ResponseEntity<StockMovement> createStockMovement(
            @Valid @RequestBody StockMovementRequest request) {

        StockMovement movement =
                stockMovementService.createStockMovement(request);

        return ResponseEntity.status(201).body(movement);
    }

    @GetMapping
    public ResponseEntity<PageResponse<StockMovementResponse>>
    getAllStockMovements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must be greater than or equal to 0"
            );
        }

        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException(
                    "Size must be between 1 and " + MAX_SIZE
            );
        }

        Sort.Direction sortDirection =
                direction.equalsIgnoreCase("asc")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        PageResponse<StockMovementResponse> movements =
                stockMovementService.getAllStockMovements(pageable);

        return ResponseEntity.ok(movements);
    }

    @GetMapping("/warehouse")
    public ResponseEntity<List<StockMovementResponse>>
    getStockMovementsByWarehouse(
            @RequestParam Long warehouseId) {

        List<StockMovementResponse> movements =
                stockMovementService
                        .getStockMovementsByWarehouse(warehouseId);

        return ResponseEntity.ok(movements);
    }

    @GetMapping("/product")
    public ResponseEntity<List<StockMovementResponse>>
    getStockMovementsByProduct(
            @RequestParam Long productId) {

        List<StockMovementResponse> movements =
                stockMovementService
                        .getStockMovementsByProduct(productId);

        return ResponseEntity.ok(movements);
    }

    @GetMapping("/search")
    public ResponseEntity<List<StockMovementResponse>>
    getStockMovementsByWarehouseAndProduct(
            @RequestParam Long warehouseId,
            @RequestParam Long productId) {

        List<StockMovementResponse> movements =
                stockMovementService
                        .getStockMovementsByWarehouseAndProduct(
                                warehouseId,
                                productId
                        );

        return ResponseEntity.ok(movements);
    }

    @GetMapping("/type")
    public ResponseEntity<List<StockMovementResponse>>
    getStockMovementsByType(
            @RequestParam MovementType type) {

        List<StockMovementResponse> movements =
                stockMovementService
                        .getStockMovementsByType(type);

        return ResponseEntity.ok(movements);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<StockMovementResponse>>
    getStockMovementsByDateRange(
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {

        List<StockMovementResponse> movements =
                stockMovementService
                        .getStockMovementsByDateRange(
                                startDate,
                                endDate
                        );

        return ResponseEntity.ok(movements);
    }

    @GetMapping("/filter")
    public ResponseEntity<PageResponse<StockMovementResponse>>
    getFilteredStockMovements(

            @RequestParam(required = false) @Positive(message = "Warehouse ID must be greater than 0")
            Long warehouseId,

            @RequestParam(required = false) @Positive(message = "Product ID must be greater than 0") Long productId,

            @RequestParam(required = false) MovementType type,

            @RequestParam(required = false) LocalDateTime startDate,

            @RequestParam(required = false) LocalDateTime endDate,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "desc") String direction) {

        Pageable pageable = PaginationUtils.createPageable(
                page,
                size,
                sortBy,
                direction
        );

        PageResponse<StockMovementResponse> movements =
                stockMovementService.getFilteredStockMovements(
                        warehouseId,
                        productId,
                        type,
                        startDate,
                        endDate,
                        pageable
                );

        return ResponseEntity.ok(movements);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StockMovementResponse>
    getStockMovementById(@PathVariable Long id) {

        StockMovementResponse movement =
                stockMovementService.getStockMovementById(id);

        return ResponseEntity.ok(movement);
    }

    @GetMapping("/summary")
    public ResponseEntity<StockMovementSummaryResponse>
    getStockMovementSummary() {

        StockMovementSummaryResponse summary =
                stockMovementService.getStockMovementSummary();

        return ResponseEntity.ok(summary);
    }
}