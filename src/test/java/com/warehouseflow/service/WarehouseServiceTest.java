package com.warehouseflow.service;

import com.warehouseflow.dto.WarehouseRequest;
import com.warehouseflow.entity.Warehouse;
import com.warehouseflow.exception.WarehouseAlreadyExistsException;
import com.warehouseflow.exception.WarehouseNotFoundException;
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
class WarehouseServiceTest {

    @Mock
    private WarehouseRepository warehouseRepository;

    @InjectMocks
    private WarehouseService warehouseService;

    private WarehouseRequest request;

    @BeforeEach
    void setUp() {

        request = new WarehouseRequest();

        request.setCode("HYD01");
        request.setName("Hyderabad Central Warehouse");
        request.setLocation("Hyderabad");
    }

    @Test
    void testGetAllWarehouses() {

        Warehouse warehouse = new Warehouse();

        when(warehouseRepository.findAll())
                .thenReturn(List.of(warehouse));

        List<Warehouse> result =
                warehouseService.getAllWarehouses();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertSame(warehouse, result.get(0));

        verify(warehouseRepository)
                .findAll();
    }

    @Test
    void testCreateWarehouseSuccessfully() {

        when(warehouseRepository.existsByCode("HYD01"))
                .thenReturn(false);

        when(warehouseRepository.save(any(Warehouse.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Warehouse result =
                warehouseService.createWarehouse(request);

        assertNotNull(result);
        assertEquals("HYD01", result.getCode());
        assertEquals(
                "Hyderabad Central Warehouse",
                result.getName()
        );
        assertEquals("Hyderabad", result.getLocation());

        verify(warehouseRepository)
                .existsByCode("HYD01");

        verify(warehouseRepository)
                .save(any(Warehouse.class));
    }

    @Test
    void testCreateWarehouseWhenCodeAlreadyExists() {

        when(warehouseRepository.existsByCode("HYD01"))
                .thenReturn(true);

        WarehouseAlreadyExistsException exception =
                assertThrows(
                        WarehouseAlreadyExistsException.class,
                        () -> warehouseService.createWarehouse(request)
                );

        assertEquals(
                "Warehouse with code 'HYD01' already exists",
                exception.getMessage()
        );

        verify(warehouseRepository)
                .existsByCode("HYD01");

        verify(warehouseRepository, never())
                .save(any(Warehouse.class));
    }

    @Test
    void testGetWarehouseById() {

        Warehouse warehouse = new Warehouse();

        when(warehouseRepository.findById(1L))
                .thenReturn(Optional.of(warehouse));

        Warehouse result =
                warehouseService.getWarehouseById(1L);

        assertNotNull(result);
        assertSame(warehouse, result);

        verify(warehouseRepository)
                .findById(1L);
    }

    @Test
    void testGetWarehouseByIdWhenNotFound() {

        when(warehouseRepository.findById(999L))
                .thenReturn(Optional.empty());

        WarehouseNotFoundException exception =
                assertThrows(
                        WarehouseNotFoundException.class,
                        () -> warehouseService.getWarehouseById(999L)
                );

        assertEquals(
                "Warehouse with id '999' not found",
                exception.getMessage()
        );

        verify(warehouseRepository)
                .findById(999L);
    }

    @Test
    void testUpdateWarehouseSuccessfully() {

        Warehouse warehouse = new Warehouse();

        warehouse.setCode("OLD01");
        warehouse.setName("Old Warehouse");
        warehouse.setLocation("Old Location");

        when(warehouseRepository.findById(1L))
                .thenReturn(Optional.of(warehouse));

        when(warehouseRepository.findByCode("HYD01"))
                .thenReturn(Optional.empty());

        when(warehouseRepository.save(any(Warehouse.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Warehouse result =
                warehouseService.updateWarehouse(1L, request);

        assertNotNull(result);

        assertEquals("HYD01", result.getCode());
        assertEquals(
                "Hyderabad Central Warehouse",
                result.getName()
        );
        assertEquals("Hyderabad", result.getLocation());

        verify(warehouseRepository)
                .findById(1L);

        verify(warehouseRepository)
                .findByCode("HYD01");

        verify(warehouseRepository)
                .save(warehouse);
    }

    @Test
    void testUpdateWarehouseWhenCodeAlreadyExists() {

        Warehouse warehouse = new Warehouse();
        warehouse.setCode("OLD01");

        Warehouse existingWarehouse = new Warehouse();
        existingWarehouse.setCode("HYD01");
        existingWarehouse.setId(2L);

        when(warehouseRepository.findById(1L))
                .thenReturn(Optional.of(warehouse));

        when(warehouseRepository.findByCode("HYD01"))
                .thenReturn(Optional.of(existingWarehouse));

        WarehouseAlreadyExistsException exception =
                assertThrows(
                        WarehouseAlreadyExistsException.class,
                        () -> warehouseService.updateWarehouse(1L, request)
                );

        assertEquals(
                "Warehouse with code 'HYD01' already exists",
                exception.getMessage()
        );

        verify(warehouseRepository, never())
                .save(any(Warehouse.class));
    }

    @Test
    void testDeleteWarehouseSuccessfully() {

        Warehouse warehouse = new Warehouse();

        when(warehouseRepository.findById(1L))
                .thenReturn(Optional.of(warehouse));

        warehouseService.deleteWarehouse(1L);

        verify(warehouseRepository)
                .findById(1L);

        verify(warehouseRepository)
                .delete(warehouse);
    }
}