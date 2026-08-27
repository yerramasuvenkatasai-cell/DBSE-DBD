package com.klh.pharma.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class PurchaseOrderRequest {
    private Long supplierId;
    private LocalDate expectedDeliveryDate;
    private List<Item> items;

    @Data
    public static class Item {
        private Long medicineId;
        private Integer quantity;
        private BigDecimal unitPrice;
    }
}
