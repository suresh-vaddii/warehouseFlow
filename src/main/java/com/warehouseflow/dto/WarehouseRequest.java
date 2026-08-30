package com.warehouseflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class WarehouseRequest {

    @NotBlank(message = "Warehouse code is required")
    @Size(max = 20, message = "Warehouse code must be at most 20 characters")
    private String code;

    @NotBlank(message = "Warehouse name is required")
    @Size(max = 100, message = "Warehouse name must be at most 100 characters")
    private String name;

    @NotBlank(message = "Warehouse location is required")
    @Size(max = 100, message = "Warehouse location must be at most 100 characters")
    private String location;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}