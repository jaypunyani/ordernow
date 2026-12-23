package com.shop.shipping.consumer;

import com.shop.shipping.events.PaymentCompletedEvent;
import com.shop.shipping.service.ShipmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PaymentEventConsumer {

    private final ShipmentService shippingService;

    @Autowired
    public PaymentEventConsumer(ShipmentService shippingService) {
        this.shippingService = shippingService;
    }

    @KafkaListener(
            topics = "payment-completed-topic",
            groupId = "shipping-group",
            containerFactory = "paymentKafkaListenerContainerFactory"
    )
    public void consumePaymentEvent(PaymentCompletedEvent event) {

        log.info("Payment completed for order: {}", event.getOrderId());
        shippingService.handlePaymentEvent(event);
    }
}
