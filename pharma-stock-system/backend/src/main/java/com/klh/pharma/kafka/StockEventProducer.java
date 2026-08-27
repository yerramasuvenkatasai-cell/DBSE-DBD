package com.klh.pharma.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StockEventProducer {

    public static final String STOCK_EVENTS_TOPIC = "stock-events";
    public static final String ALERT_EVENTS_TOPIC = "alert-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishStockEvent(StockEventMessage message) {
        kafkaTemplate.send(STOCK_EVENTS_TOPIC, message.getMedicineId() != null ? message.getMedicineId().toString() : "0", message);
    }

    public void publishAlertEvent(StockEventMessage message) {
        kafkaTemplate.send(ALERT_EVENTS_TOPIC, message.getMedicineId() != null ? message.getMedicineId().toString() : "0", message);
    }
}
