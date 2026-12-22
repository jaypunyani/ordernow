package com.shop.shipping.consumer;

import com.shop.shipping.events.PaymentCompletedEvent;
import com.shop.shipping.service.ShipmentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventConsumer {

    private final ShipmentService shippingService;

    public PaymentEventConsumer(ShipmentService shippingService) {
        this.shippingService = shippingService;
    }

    @KafkaListener(
            topics = "payment-completed",
            groupId = "shipping-group"
    )
    public void consumePaymentEvent(PaymentCompletedEvent event) {

        System.out.println(
                "Payment completed for order: " + event.getOrderId()
        );

        shippingService.createShipment(event);
    }
}
