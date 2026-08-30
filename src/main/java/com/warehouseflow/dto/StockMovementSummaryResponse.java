package com.warehouseflow.dto;

public class StockMovementSummaryResponse {

    private Long totalStockInQuantity;

    private Long totalStockOutQuantity;

    private Long totalMovementCount;

    public Long getTotalStockInQuantity() {
        return totalStockInQuantity;
    }

    public void setTotalStockInQuantity(Long totalStockInQuantity) {
        this.totalStockInQuantity = totalStockInQuantity;
    }

    public Long getTotalStockOutQuantity() {
        return totalStockOutQuantity;
    }

    public void setTotalStockOutQuantity(Long totalStockOutQuantity) {
        this.totalStockOutQuantity = totalStockOutQuantity;
    }

    public Long getTotalMovementCount() {
        return totalMovementCount;
    }

    public void setTotalMovementCount(Long totalMovementCount) {
        this.totalMovementCount = totalMovementCount;
    }
}