package com.klh.pharma.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockEventMessage {
    private String eventType;   // STOCK_IN, STOCK_OUT, LOW_STOCK_ALERT, EXPIRY_ALERT, PO_RECEIVED
    private Long medicineId;
    private String medicineName;
    private Long batchId;
    private String batchNumber;
    private Integer quantity;
    private String message;
    private String triggeredBy;
    private LocalDateTime timestamp;
}
