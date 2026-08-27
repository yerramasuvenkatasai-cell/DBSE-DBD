package com.klh.pharma.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Listens for stock and alert events. In a full deployment this would fan out to
 * email/SMS notification services, push to a WebSocket for the live dashboard,
 * and feed the audit/report pipeline. Kept as a logging stub here so the scaffold
 * runs standalone without extra infrastructure wiring.
 */
@Component
@Slf4j
public class StockEventConsumer {

    @KafkaListener(topics = StockEventProducer.STOCK_EVENTS_TOPIC, groupId = "pharma-stock-group")
    public void consumeStockEvent(StockEventMessage message) {
        log.info("[stock-events] {} | medicine={} batch={} qty={} by={}",
                message.getEventType(), message.getMedicineName(), message.getBatchNumber(),
                message.getQuantity(), message.getTriggeredBy());
    }

    @KafkaListener(topics = StockEventProducer.ALERT_EVENTS_TOPIC, groupId = "pharma-stock-group")
    public void consumeAlertEvent(StockEventMessage message) {
        log.warn("[alert-events] {} | {}", message.getEventType(), message.getMessage());
    }
}
