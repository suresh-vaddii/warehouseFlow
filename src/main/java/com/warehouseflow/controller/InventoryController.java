package com.warehouseflow.controller;

import com.warehouseflow.dto.InventoryRequest;
import com.warehouseflow.entity.Inventory;
import com.warehouseflow.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.warehouseflow.dto.InventoryResponse;
import java.util.*;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<Inventory> createInventory(
            @Valid @RequestBody InventoryRequest request) {

        Inventory inventory = inventoryService.createInventory(request);

        return ResponseEntity.status(201).body(inventory);
    }

    @GetMapping
    public ResponseEntity<List<InventoryResponse>> getAllInventory() {

        List<InventoryResponse> inventory =
                inventoryService.getAllInventory();

        return ResponseEntity.ok(inventory);
    }
}