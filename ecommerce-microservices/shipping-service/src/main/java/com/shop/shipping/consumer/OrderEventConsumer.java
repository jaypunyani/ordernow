package com.shop.shipping.consumer;

import com.shop.shipping.events.OrderCreatedEvent;
import com.shop.shipping.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final ShipmentService shippingService;

    @KafkaListener(
            topics = "order-created",
            groupId = "shipping-group",
            containerFactory = "orderKafkaListenerContainerFactory"
    )
    public void consumeOrderEvent(OrderCreatedEvent event) {

        log.info("Order event received. Customer: {}, Order: {}",
                event.getCustomerId(), event.getOrderId());

        shippingService.handleOrderEvent(event);
    }
}
