package com.shop.payment.consumer;

import com.shop.payment.events.InventoryReservedEvent;
import com.shop.payment.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PaymentEventConsumer {
    private final PaymentService paymentService;

    public PaymentEventConsumer(
            PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @KafkaListener(
            topics = "inventory-reserved",
            groupId = "payment-group"
    )
    public void consumeInventoryEvent(InventoryReservedEvent event) {

        try {
            log.info("Received Inventory Event: {}", event);
            paymentService.processPayment(event);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to read inventory event", e
            );
        }
    }
}
