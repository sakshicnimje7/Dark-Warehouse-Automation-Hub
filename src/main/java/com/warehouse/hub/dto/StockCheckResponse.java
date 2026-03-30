package com.warehouse.hub.dto;

public class StockCheckResponse {

    private String materialId;
    private Integer quantity;
    private Integer threshold;
    private Boolean belowThreshold;

    public String getMaterialId() {
        return materialId;
    }

    public void setMaterialId(String materialId) {
        this.materialId = materialId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getThreshold() {
        return threshold;
    }

    public void setThreshold(Integer threshold) {
        this.threshold = threshold;
    }

    public Boolean getBelowThreshold() {
        return belowThreshold;
    }

    public void setBelowThreshold(Boolean belowThreshold) {
        this.belowThreshold = belowThreshold;
    }
}
