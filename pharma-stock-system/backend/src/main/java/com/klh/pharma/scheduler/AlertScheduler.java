package com.klh.pharma.scheduler;

import com.klh.pharma.entity.Batch;
import com.klh.pharma.entity.Medicine;
import com.klh.pharma.kafka.StockEventMessage;
import com.klh.pharma.kafka.StockEventProducer;
import com.klh.pharma.repository.BatchRepository;
import com.klh.pharma.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Runs daily to:
 *  1) flag batches nearing expiry (within 30 days) or already expired,
 *  2) flag medicines whose total stock has fallen to/below their reorder level,
 * and publishes each as an alert event on Kafka so notification/report
 * consumers pick them up asynchronously. This is the "automatic replenishment"
 * signal referenced in the abstract — it raises the flag for procurement to act
 * on (e.g. auto-draft a purchase order) rather than silently placing orders.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AlertScheduler {

    private static final int EXPIRY_WARNING_DAYS = 30;

    private final BatchRepository batchRepository;
    private final MedicineRepository medicineRepository;
    private final StockEventProducer stockEventProducer;

    // Runs every day at 6 AM server time. For local testing, also runs 60s after startup.
    @Scheduled(cron = "0 0 6 * * *")
    public void runDailyChecks() {
        checkExpiries();
        checkLowStock();
    }

    @Scheduled(initialDelay = 60_000, fixedDelay = Long.MAX_VALUE)
    public void runOnceAtStartupForDemo() {
        log.info("Running initial expiry/low-stock scan...");
        checkExpiries();
        checkLowStock();
    }

    private void checkExpiries() {
        List<Batch> expired = batchRepository.findByExpiryDateBeforeAndQuantityGreaterThan(
                java.time.LocalDate.now(), 0);
        List<Batch> expiringSoon = batchRepository.findByExpiryDateBetweenAndQuantityGreaterThan(
                java.time.LocalDate.now(), java.time.LocalDate.now().plusDays(EXPIRY_WARNING_DAYS), 0);

        for (Batch batch : expired) {
            publish("EXPIRED", batch, "Batch " + batch.getBatchNumber() + " of " + batch.getMedicine().getName()
                    + " expired on " + batch.getExpiryDate());
        }
        for (Batch batch : expiringSoon) {
            publish("EXPIRY_ALERT", batch, "Batch " + batch.getBatchNumber() + " of " + batch.getMedicine().getName()
                    + " expires on " + batch.getExpiryDate());
        }
    }

    private void checkLowStock() {
        List<Medicine> all = medicineRepository.findAll();
        for (Medicine medicine : all) {
            Integer total = batchRepository.getTotalStockForMedicine(medicine.getId());
            if (total == null) total = 0;
            if (total <= medicine.getReorderLevel()) {
                stockEventProducer.publishAlertEvent(new StockEventMessage(
                        "LOW_STOCK_ALERT",
                        medicine.getId(),
                        medicine.getName(),
                        null, null, total,
                        "Auto-replenishment suggested: " + medicine.getName() + " at " + total
                                + " units (reorder level " + medicine.getReorderLevel() + ")",
                        "SYSTEM",
                        LocalDateTime.now()
                ));
            }
        }
    }

    private void publish(String eventType, Batch batch, String message) {
        stockEventProducer.publishAlertEvent(new StockEventMessage(
                eventType,
                batch.getMedicine().getId(),
                batch.getMedicine().getName(),
                batch.getId(),
                batch.getBatchNumber(),
                batch.getQuantity(),
                message,
                "SYSTEM",
                LocalDateTime.now()
        ));
    }
}
