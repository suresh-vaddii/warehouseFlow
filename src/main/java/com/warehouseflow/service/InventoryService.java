package com.warehouseflow.service;

import com.warehouseflow.dto.InventoryRequest;
import com.warehouseflow.entity.Inventory;
import com.warehouseflow.entity.Product;
import com.warehouseflow.entity.Warehouse;
import com.warehouseflow.exception.ProductNotFoundException;
import com.warehouseflow.exception.WarehouseNotFoundException;
import com.warehouseflow.repository.InventoryRepository;
import com.warehouseflow.repository.ProductRepository;
import com.warehouseflow.repository.WarehouseRepository;
import com.warehouseflow.exception.InventoryAlreadyExistsException;
import org.springframework.stereotype.Service;
import com.warehouseflow.dto.InventoryResponse;

import java.util.*;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;

    public InventoryService(
            InventoryRepository inventoryRepository,
            WarehouseRepository warehouseRepository,
            ProductRepository productRepository) {

        this.inventoryRepository = inventoryRepository;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
    }

    public Inventory createInventory(InventoryRequest request) {

        Warehouse warehouse = warehouseRepository
                .findById(request.getWarehouseId())
                .orElseThrow(() ->
                        new WarehouseNotFoundException(
                                "Warehouse with id '" +
                                        request.getWarehouseId() +
                                        "' not found"
                        )
                );

        Product product = productRepository
                .findById(request.getProductId())
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product with id '" +
                                        request.getProductId() +
                                        "' not found"
                        )
                );

        if (inventoryRepository
                .findByWarehouseIdAndProductId(
                        request.getWarehouseId(),
                        request.getProductId()
                )
                .isPresent()) {

            throw new InventoryAlreadyExistsException(
                    "Inventory already exists for this warehouse and product"
            );
        }

        Inventory inventory = new Inventory();

        inventory.setWarehouse(warehouse);
        inventory.setProduct(product);
        inventory.setQuantity(request.getQuantity());

        return inventoryRepository.save(inventory);
    }

    public List<InventoryResponse> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::mapToInventoryResponse)
                .toList();
    }

    private InventoryResponse mapToInventoryResponse(Inventory inventory) {

        InventoryResponse response = new InventoryResponse();

        response.setId(inventory.getId());

        response.setWarehouseId(inventory.getWarehouse().getId());
        response.setWarehouseCode(inventory.getWarehouse().getCode());

        response.setProductId(inventory.getProduct().getId());
        response.setProductCode(inventory.getProduct().getCode());
        response.setProductName(inventory.getProduct().getName());

        response.setQuantity(inventory.getQuantity());

        return response;
    }
}