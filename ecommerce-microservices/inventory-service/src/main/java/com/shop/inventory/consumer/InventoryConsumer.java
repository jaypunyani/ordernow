package com.shop.inventory.consumer;

import com.shop.inventory.dto.ReservationRequest;
import com.shop.inventory.dto.ReservationResponse;
import com.shop.inventory.events.InventoryReservedEvent;
import com.shop.inventory.service.InventoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class InventoryConsumer {

    private InventoryService inventoryService;

    public InventoryConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @KafkaListener(
            topics = "order-created",
            groupId = "inventory-group"
    )
    public void consumeOrder(OrderCreatedEvent event) {

        log.info("Order ID: " + event.getOrderId());
        log.info("Product ID: " + event.getProductId());
        log.info("Quantity: " + event.getQuantity());

        // Check available stock
        // Reserve inventory

        try {
            log.info("Received order event: {}", event);

            inventoryService.reserve(event);

            log.info("Inventory event published for order: {}",
                    event.getOrderId());

        } catch (Exception ex) {

            log.error("Error processing order event: {}", event, ex);

            throw ex;
        }
    }
}
