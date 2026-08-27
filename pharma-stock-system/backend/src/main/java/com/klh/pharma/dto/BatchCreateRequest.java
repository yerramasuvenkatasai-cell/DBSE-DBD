package com.klh.pharma.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BatchCreateRequest {
    @NotNull
    private String batchNumber;
    @NotNull
    private Long medicineId;
    private Long supplierId;
    @NotNull
    private Long warehouseId;
    @NotNull
    private LocalDate manufactureDate;
    @NotNull
    private LocalDate expiryDate;
    @NotNull
    private Integer quantity;
    @NotNull
    private BigDecimal unitPrice;
}
