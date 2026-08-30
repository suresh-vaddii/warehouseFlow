package com.warehouseflow.service;

import com.warehouseflow.entity.Warehouse;
import com.warehouseflow.repository.WarehouseRepository;
import com.warehouseflow.dto.WarehouseRequest;
import com.warehouseflow.exception.WarehouseAlreadyExistsException;
import com.warehouseflow.exception.WarehouseNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.*;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public WarehouseService(WarehouseRepository warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }
    public List<Warehouse> getAllWarehouses(){
        return warehouseRepository.findAll();
    }

    public Warehouse createWarehouse(WarehouseRequest request) {
        if (warehouseRepository.existsByCode(request.getCode())) {

            throw new WarehouseAlreadyExistsException(
                    "Warehouse with code '" + request.getCode() + "' already exists"
            );
        }

        Warehouse warehouse = new Warehouse();

        warehouse.setCode(request.getCode());
        warehouse.setName(request.getName());
        warehouse.setLocation(request.getLocation());

        return warehouseRepository.save(warehouse);
    }

    public Warehouse getWarehouseById(Long id) {

        return warehouseRepository.findById(id)
                .orElseThrow(() ->
                        new WarehouseNotFoundException(
                                "Warehouse with id '" + id + "' not found"
                        )
                );
    }

    public Warehouse updateWarehouse(Long id, WarehouseRequest request) {

        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() ->
                        new WarehouseNotFoundException(
                                "Warehouse with id '" + id + "' not found"
                        )
                );

        warehouseRepository.findByCode(request.getCode())
                .ifPresent(existingWarehouse -> {

                    if (!existingWarehouse.getId().equals(id)) {
                        throw new WarehouseAlreadyExistsException(
                                "Warehouse with code '" + request.getCode()
                                        + "' already exists"
                        );
                    }
                });

        warehouse.setCode(request.getCode());
        warehouse.setName(request.getName());
        warehouse.setLocation(request.getLocation());

        return warehouseRepository.save(warehouse);
    }

    public void deleteWarehouse(Long id) {

        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() ->
                        new WarehouseNotFoundException(
                                "Warehouse with id '" + id + "' not found"
                        )
                );

        warehouseRepository.delete(warehouse);
    }
}