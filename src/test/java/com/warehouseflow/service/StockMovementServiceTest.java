package com.warehouseflow.service;

import com.warehouseflow.repository.InventoryRepository;
import com.warehouseflow.repository.StockMovementRepository;
import com.warehouseflow.entity.Inventory;
import com.warehouseflow.entity.MovementType;
import com.warehouseflow.entity.StockMovement;
import com.warehouseflow.entity.Warehouse;
import com.warehouseflow.entity.Product;
import com.warehouseflow.dto.StockMovementRequest;
import com.warehouseflow.dto.StockMovementResponse;
import com.warehouseflow.exception.StockMovementNotFoundException;
import com.warehouseflow.exception.InsufficientStockException;
import com.warehouseflow.exception.InventoryNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;
import java.time.LocalDateTime;
import java.util.Optional;
import com.warehouseflow.dto.StockMovementSummaryResponse;
import com.warehouseflow.dto.PageResponse;
import com.warehouseflow.dto.StockMovementResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class StockMovementServiceTest {

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private StockMovementService stockMovementService;

    private Inventory inventory;

    private StockMovementRequest request;

    @BeforeEach
    void setUp() {

        Warehouse warehouse = new Warehouse();
        warehouse.setId(1L);

        Product product = new Product();

        inventory = new Inventory();
        inventory.setWarehouse(warehouse);
        inventory.setProduct(product);
        inventory.setQuantity(100);

        request = new StockMovementRequest();
        request.setWarehouseId(1L);
        request.setProductId(1L);
        request.setType(MovementType.STOCK_IN);
        request.setQuantity(50);
        request.setReference("TEST-STOCK-IN");
    }

    @Test
    void testStockIn() {
        when(inventoryRepository
                .findByWarehouseIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(inventory));

        StockMovement savedMovement = new StockMovement();
        savedMovement.setType(MovementType.STOCK_IN);
        savedMovement.setQuantity(50);
        savedMovement.setReference("TEST-STOCK-IN");

        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenReturn(savedMovement);

        stockMovementService.createStockMovement(request);

        assertEquals(150, inventory.getQuantity());

        verify(inventoryRepository)
                .save(inventory);

        verify(stockMovementRepository)
                .save(any(StockMovement.class));
    }

    @Test
    void testStockOut() {

        request.setType(MovementType.STOCK_OUT);
        request.setQuantity(30);

        when(inventoryRepository
                .findByWarehouseIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(inventory));

        StockMovement savedMovement = new StockMovement();
        savedMovement.setType(MovementType.STOCK_OUT);
        savedMovement.setQuantity(30);
        savedMovement.setReference("TEST-STOCK-OUT");

        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenReturn(savedMovement);

        stockMovementService.createStockMovement(request);

        assertEquals(70, inventory.getQuantity());

        verify(inventoryRepository)
                .save(inventory);

        verify(stockMovementRepository)
                .save(any(StockMovement.class));
    }

    @Test
    void testStockOutWithInsufficientQuantity() {

        request.setType(MovementType.STOCK_OUT);
        request.setQuantity(150);

        when(inventoryRepository
                .findByWarehouseIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(inventory));

        assertThrows(
                InsufficientStockException.class,
                () -> stockMovementService.createStockMovement(request)
        );

        assertEquals(100, inventory.getQuantity());

        verify(inventoryRepository, never())
                .save(any(Inventory.class));

        verify(stockMovementRepository, never())
                .save(any(StockMovement.class));
    }

    @Test
    void testStockInSavesCorrectMovementDetails() {

        when(inventoryRepository
                .findByWarehouseIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(inventory));

        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        stockMovementService.createStockMovement(request);

        ArgumentCaptor<StockMovement> movementCaptor =
                ArgumentCaptor.forClass(StockMovement.class);

        verify(stockMovementRepository)
                .save(movementCaptor.capture());

        StockMovement capturedMovement =
                movementCaptor.getValue();

        assertEquals(MovementType.STOCK_IN,
                capturedMovement.getType());

        assertEquals(50,
                capturedMovement.getQuantity());

        assertEquals("TEST-STOCK-IN",
                capturedMovement.getReference());

        assertEquals(inventory,
                capturedMovement.getInventory());
    }

    @Test
    void testStockMovementWhenInventoryNotFound() {

        when(inventoryRepository
                .findByWarehouseIdAndProductId(1L, 1L))
                .thenReturn(Optional.empty());

        InventoryNotFoundException exception =
                assertThrows(
                        InventoryNotFoundException.class,
                        () -> stockMovementService.createStockMovement(request)
                );

        assertEquals(
                "Inventory not found for the given warehouse and product",
                exception.getMessage()
        );

        verify(inventoryRepository)
                .findByWarehouseIdAndProductId(1L, 1L);

        verify(inventoryRepository, never())
                .save(any(Inventory.class));

        verify(stockMovementRepository, never())
                .save(any(StockMovement.class));
    }

    @Test
    void testCreateStockMovementReturnsSavedMovement() {

        when(inventoryRepository
                .findByWarehouseIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(inventory));

        StockMovement savedMovement = new StockMovement();
        savedMovement.setInventory(inventory);
        savedMovement.setType(MovementType.STOCK_IN);
        savedMovement.setQuantity(50);
        savedMovement.setReference("TEST-STOCK-IN");

        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenReturn(savedMovement);

        StockMovement result =
                stockMovementService.createStockMovement(request);

        assertEquals(MovementType.STOCK_IN, result.getType());
        assertEquals(50, result.getQuantity());
        assertEquals("TEST-STOCK-IN", result.getReference());
        assertEquals(inventory, result.getInventory());

        verify(inventoryRepository)
                .save(inventory);

        verify(stockMovementRepository)
                .save(any(StockMovement.class));
    }

    @Test
    void testStockMovementCreatedAtIsSet() {

        when(inventoryRepository
                .findByWarehouseIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(inventory));

        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LocalDateTime before =
                LocalDateTime.now().minusSeconds(1);

        StockMovement result =
                stockMovementService.createStockMovement(request);

        LocalDateTime after =
                LocalDateTime.now().plusSeconds(1);

        assertNotNull(result.getCreatedAt());

        assertFalse(result.getCreatedAt().isBefore(before));

        assertFalse(result.getCreatedAt().isAfter(after));
    }

    @Test
    void testGetStockMovementById() {

        StockMovement movement = new StockMovement();
        movement.setInventory(inventory);
        movement.setType(MovementType.STOCK_IN);
        movement.setQuantity(50);
        movement.setReference("TEST-MOVEMENT");

        when(stockMovementRepository.findById(1L))
                .thenReturn(Optional.of(movement));

        StockMovementResponse result =
                stockMovementService.getStockMovementById(1L);

        assertNotNull(result);

        verify(stockMovementRepository)
                .findById(1L);
    }

    @Test
    void testGetStockMovementByIdWhenNotFound() {

        when(stockMovementRepository.findById(999L))
                .thenReturn(Optional.empty());

        StockMovementNotFoundException exception =
                assertThrows(
                        StockMovementNotFoundException.class,
                        () -> stockMovementService.getStockMovementById(999L)
                );

        assertEquals(
                "Stock movement not found with ID: 999",
                exception.getMessage()
        );

        verify(stockMovementRepository)
                .findById(999L);
    }

    @Test
    void testGetStockMovementSummary() {

        when(stockMovementRepository
                .getTotalQuantityByType(MovementType.STOCK_IN))
                .thenReturn(150L);

        when(stockMovementRepository
                .getTotalQuantityByType(MovementType.STOCK_OUT))
                .thenReturn(50L);

        when(stockMovementRepository.count())
                .thenReturn(10L);

        StockMovementSummaryResponse result =
                stockMovementService.getStockMovementSummary();

        assertNotNull(result);

        assertEquals(
                150L,
                result.getTotalStockInQuantity()
        );

        assertEquals(
                50L,
                result.getTotalStockOutQuantity()
        );

        assertEquals(
                10L,
                result.getTotalMovementCount()
        );

        verify(stockMovementRepository)
                .getTotalQuantityByType(MovementType.STOCK_IN);

        verify(stockMovementRepository)
                .getTotalQuantityByType(MovementType.STOCK_OUT);

        verify(stockMovementRepository)
                .count();
    }

    @Test
    void testGetFilteredStockMovements() {

        Pageable pageable = PageRequest.of(0, 10);

        StockMovement movement = new StockMovement();
        movement.setInventory(inventory);
        movement.setType(MovementType.STOCK_IN);
        movement.setQuantity(50);
        movement.setReference("TEST-FILTER");

        Page<StockMovement> movementPage =
                new PageImpl<>(
                        List.of(movement),
                        pageable,
                        1
                );

        when(stockMovementRepository.findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                eq(pageable)
        )).thenReturn(movementPage);

        PageResponse<StockMovementResponse> result =
                stockMovementService.getFilteredStockMovements(
                        1L,
                        1L,
                        MovementType.STOCK_IN,
                        null,
                        null,
                        pageable
                );

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(0, result.getPage());
        assertEquals(10, result.getSize());
        assertEquals(1L, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.isLast());

        verify(stockMovementRepository)
                .findAll(
                        any(org.springframework.data.jpa.domain.Specification.class),
                        eq(pageable)
                );
    }

    @Test
    void testGetFilteredStockMovementsWithInvalidDateRange() {

        Pageable pageable = PageRequest.of(0, 10);

        LocalDateTime startDate =
                LocalDateTime.of(2026, 8, 25, 10, 0);

        LocalDateTime endDate =
                LocalDateTime.of(2026, 8, 20, 10, 0);

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> stockMovementService.getFilteredStockMovements(
                                1L,
                                1L,
                                MovementType.STOCK_IN,
                                startDate,
                                endDate,
                                pageable
                        )
                );

        assertEquals(
                "Start date must be before or equal to end date",
                exception.getMessage()
        );

        verify(stockMovementRepository, never())
                .findAll(
                        any(org.springframework.data.jpa.domain.Specification.class),
                        any(Pageable.class)
                );
    }
}