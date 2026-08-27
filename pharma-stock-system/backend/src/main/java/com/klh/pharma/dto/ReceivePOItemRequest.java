package com.klh.pharma.dto;

import lombok.Data;

@Data
public class ReceivePOItemRequest {
    private Long poItemId;
    private Integer receivedQuantity;
    private String batchNumber;
    private java.time.LocalDate manufactureDate;
    private java.time.LocalDate expiryDate;
    private Long warehouseId;
}
