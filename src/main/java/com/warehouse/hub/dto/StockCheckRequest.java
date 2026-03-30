package com.warehouse.hub.dto;

import jakarta.validation.constraints.NotBlank;

public class StockCheckRequest {

    @NotBlank
    private String materialId;

    public String getMaterialId() {
        return materialId;
    }

    public void setMaterialId(String materialId) {
        this.materialId = materialId;
    }
}
