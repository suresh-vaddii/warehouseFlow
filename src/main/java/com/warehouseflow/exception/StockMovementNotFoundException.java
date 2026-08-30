package com.warehouseflow.exception;

public class StockMovementNotFoundException extends RuntimeException {

    public StockMovementNotFoundException(String message) {
        super(message);
    }
}