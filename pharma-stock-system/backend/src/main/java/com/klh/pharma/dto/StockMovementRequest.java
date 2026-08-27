package com.klh.pharma.dto;

import com.klh.pharma.entity.StockTransaction;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class StockMovementRequest {
    @NotNull
    private Long batchId;
    @NotNull
    private StockTransaction.Type type;
    @NotNull @Positive
    private Integer quantity;
    private String fromWarehouse;
    private String toWarehouse;
    private String remarks;
}
