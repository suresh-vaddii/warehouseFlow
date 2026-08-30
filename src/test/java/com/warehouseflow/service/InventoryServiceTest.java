package com.warehouseflow.service;

import com.warehouseflow.dto.InventoryRequest;
import com.warehouseflow.dto.InventoryResponse;
import com.warehouseflow.entity.Inventory;
import com.warehouseflow.entity.Product;
import com.warehouseflow.entity.Warehouse;
import com.warehouseflow.exception.InventoryAlreadyExistsException;
import com.warehouseflow.exception.ProductNotFoundException;
import com.warehouseflow.exception.WarehouseNotFoundException;
import com.warehouseflow.repository.InventoryRepository;
import com.warehouseflow.repository.ProductRepository;
import com.warehouseflow.repository.WarehouseRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private InventoryRequest request;

    private Warehouse warehouse;

    private Product product;

    @BeforeEach
    void setUp() {

        request = new InventoryRequest();
        request.setWarehouseId(1L);
        request.setProductId(1L);
        request.setQuantity(100);

        warehouse = mock(Warehouse.class);
        product = mock(Product.class);
    }

    @Test
    void testCreateInventorySuccessfully() {

        when(warehouseRepository.findById(1L))
                .thenReturn(Optional.of(warehouse));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(inventoryRepository
                .findByWarehouseIdAndProductId(1L, 1L))
                .thenReturn(Optional.empty());

        when(inventoryRepository.save(any(Inventory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Inventory result =
                inventoryService.createInventory(request);

        assertNotNull(result);

        assertEquals(warehouse, result.getWarehouse());
        assertEquals(product, result.getProduct());
        assertEquals(100, result.getQuantity());

        verify(warehouseRepository)
                .findById(1L);

        verify(productRepository)
                .findById(1L);

        verify(inventoryRepository)
                .findByWarehouseIdAndProductId(1L, 1L);

        verify(inventoryRepository)
                .save(any(Inventory.class));
    }

    @Test
    void testCreateInventoryWhenWarehouseNotFound() {

        when(warehouseRepository.findById(1L))
                .thenReturn(Optional.empty());

        WarehouseNotFoundException exception =
                assertThrows(
                        WarehouseNotFoundException.class,
                        () -> inventoryService.createInventory(request)
                );

        assertEquals(
                "Warehouse with id '1' not found",
                exception.getMessage()
        );

        verify(warehouseRepository)
                .findById(1L);

        verifyNoInteractions(productRepository);

        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void testCreateInventoryWhenProductNotFound() {

        when(warehouseRepository.findById(1L))
                .thenReturn(Optional.of(warehouse));

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        ProductNotFoundException exception =
                assertThrows(
                        ProductNotFoundException.class,
                        () -> inventoryService.createInventory(request)
                );

        assertEquals(
                "Product with id '1' not found",
                exception.getMessage()
        );

        verify(warehouseRepository)
                .findById(1L);

        verify(productRepository)
                .findById(1L);

        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void testCreateInventoryWhenInventoryAlreadyExists() {

        when(warehouseRepository.findById(1L))
                .thenReturn(Optional.of(warehouse));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Inventory existingInventory = new Inventory();

        when(inventoryRepository
                .findByWarehouseIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(existingInventory));

        InventoryAlreadyExistsException exception =
                assertThrows(
                        InventoryAlreadyExistsException.class,
                        () -> inventoryService.createInventory(request)
                );

        assertEquals(
                "Inventory already exists for this warehouse and product",
                exception.getMessage()
        );

        verify(inventoryRepository)
                .findByWarehouseIdAndProductId(1L, 1L);

        verify(inventoryRepository, never())
                .save(any(Inventory.class));
    }

    @Test
    void testGetAllInventory() {

        Warehouse mockWarehouse = mock(Warehouse.class);
        Product mockProduct = mock(Product.class);

        Inventory inventory = new Inventory();

        inventory.setWarehouse(mockWarehouse);
        inventory.setProduct(mockProduct);
        inventory.setQuantity(100);

        when(mockWarehouse.getId())
                .thenReturn(1L);

        when(mockWarehouse.getCode())
                .thenReturn("HYD01");

        when(mockProduct.getId())
                .thenReturn(1L);

        when(mockProduct.getCode())
                .thenReturn("PROD01");

        when(mockProduct.getName())
                .thenReturn("Laptop");

        when(inventoryRepository.findAll())
                .thenReturn(List.of(inventory));

        List<InventoryResponse> result =
                inventoryService.getAllInventory();

        assertNotNull(result);

        assertEquals(1, result.size());

        InventoryResponse response =
                result.get(0);

        assertEquals(1L, response.getWarehouseId());
        assertEquals("HYD01", response.getWarehouseCode());

        assertEquals(1L, response.getProductId());
        assertEquals("PROD01", response.getProductCode());
        assertEquals("Laptop", response.getProductName());

        assertEquals(100, response.getQuantity());

        verify(inventoryRepository)
                .findAll();
    }
}