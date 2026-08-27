package com.klh.pharma.service;

import com.klh.pharma.dto.StockMovementRequest;
import com.klh.pharma.entity.Batch;
import com.klh.pharma.entity.StockTransaction;
import com.klh.pharma.kafka.StockEventMessage;
import com.klh.pharma.kafka.StockEventProducer;
import com.klh.pharma.repository.BatchRepository;
import com.klh.pharma.repository.StockTransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Workflow engine for all inventory movements: stock in, stock out, transfer,
 * return, disposal, and manual adjustment. Every movement updates the batch
 * quantity, writes an immutable transaction + audit record, and publishes a
 * Kafka event so notifications/dashboards/reporting stay in sync asynchronously.
 */
@Service
@RequiredArgsConstructor
public class StockTransactionService {

    private final StockTransactionRepository transactionRepository;
    private final BatchRepository batchRepository;
    private final AuditService auditService;
    private final StockEventProducer stockEventProducer;

    @Transactional
    public StockTransaction recordMovement(StockMovementRequest request, String performedBy) {
        Batch batch = batchRepository.findById(request.getBatchId())
                .orElseThrow(() -> new EntityNotFoundException("Batch not found: " + request.getBatchId()));

        applyQuantityChange(batch, request.getType(), request.getQuantity());
        batchRepository.save(batch);

        StockTransaction transaction = StockTransaction.builder()
                .batch(batch)
                .type(request.getType())
                .quantity(request.getQuantity())
                .fromWarehouse(request.getFromWarehouse())
                .toWarehouse(request.getToWarehouse())
                .performedBy(performedBy)
                .remarks(request.getRemarks())
                .timestamp(LocalDateTime.now())
                .build();
        StockTransaction saved = transactionRepository.save(transaction);

        auditService.log("STOCK_" + request.getType(), performedBy,
                "Batch " + batch.getBatchNumber() + " qty=" + request.getQuantity());

        stockEventProducer.publishStockEvent(new StockEventMessage(
                request.getType().name(),
                batch.getMedicine().getId(),
                batch.getMedicine().getName(),
                batch.getId(),
                batch.getBatchNumber(),
                request.getQuantity(),
                request.getType() + " recorded for batch " + batch.getBatchNumber(),
                performedBy,
                LocalDateTime.now()
        ));

        // Low stock check right after any outbound movement
        if (request.getType() == StockTransaction.Type.STOCK_OUT
                || request.getType() == StockTransaction.Type.TRANSFER
                || request.getType() == StockTransaction.Type.DISPOSAL) {
            int total = batchRepository.getTotalStockForMedicine(batch.getMedicine().getId());
            if (total <= batch.getMedicine().getReorderLevel()) {
                stockEventProducer.publishAlertEvent(new StockEventMessage(
                        "LOW_STOCK_ALERT",
                        batch.getMedicine().getId(),
                        batch.getMedicine().getName(),
                        null, null, total,
                        "Stock for " + batch.getMedicine().getName() + " at " + total
                                + " units, at/below reorder level " + batch.getMedicine().getReorderLevel(),
                        performedBy,
                        LocalDateTime.now()
                ));
            }
        }

        return saved;
    }

    private void applyQuantityChange(Batch batch, StockTransaction.Type type, int quantity) {
        switch (type) {
            case STOCK_IN, RETURN -> batch.setQuantity(batch.getQuantity() + quantity);
            case STOCK_OUT, TRANSFER, DISPOSAL -> {
                if (batch.getQuantity() < quantity) {
                    throw new IllegalArgumentException("Insufficient stock in batch " + batch.getBatchNumber()
                            + ": available " + batch.getQuantity() + ", requested " + quantity);
                }
                batch.setQuantity(batch.getQuantity() - quantity);
            }
            case ADJUSTMENT -> batch.setQuantity(quantity); // treated as an absolute correction
        }
    }

    public List<StockTransaction> historyForBatch(Long batchId) {
        return transactionRepository.findByBatchIdOrderByTimestampDesc(batchId);
    }

    public List<StockTransaction> findAll() {
        return transactionRepository.findAll();
    }
}
