package com.shop.inventory.service;


import com.shop.inventory.events.OrderCreatedEvent;
import com.shop.inventory.dto.InventoryRequest;
import com.shop.inventory.dto.InventoryResponse;
import com.shop.inventory.dto.ReservationRequest;
import com.shop.inventory.dto.ReservationResponse;
import com.shop.inventory.dto.StockRequest;
import com.shop.inventory.entity.Inventory;
import com.shop.inventory.entity.Reservation;
import com.shop.inventory.enums.Status;
import com.shop.inventory.events.InventoryReservedEvent;
import com.shop.inventory.mapper.InventoryMapper;
import com.shop.inventory.repository.InventoryRepository;
import com.shop.inventory.repository.ReservationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@Transactional
public class InventoryService {
    private final InventoryRepository repository;
    private final KafkaTemplate<String, InventoryReservedEvent> kafkaTemplate;
    private final ReservationRepository reservations;

    @Autowired
    public InventoryService(
            InventoryRepository repository,
            ReservationRepository reservations,
            KafkaTemplate<String, InventoryReservedEvent> kafkaTemplate) {
        this.repository = repository;
        this.reservations = reservations;
        this.kafkaTemplate = kafkaTemplate;
    }

    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
    }

    private void require(boolean valid, String message) {
        if (!valid) throw new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    @Transactional(readOnly = true)
    public InventoryResponse get(Long productId) {
        var e = repository.findByProductId(productId).orElseThrow(this::missing);
        return InventoryMapper.view(e);
    }

    public InventoryResponse add(Long productId, StockRequest r) {
        var e = repository.findLockedByProductId(productId).orElseThrow(this::missing);
        require(
                (long) e.getAvailableQuantity() + e.getReservedQuantity() + r.quantity()
                        <= Integer.MAX_VALUE,
                "Stock capacity exceeded");
        e.setAvailableQuantity(e.getAvailableQuantity() + r.quantity());
        repository.flush();
        return InventoryMapper.view(e);
    }

    public ReservationResponse reserve(Long productId, ReservationRequest r) {
        var e = repository.findLockedByProductId(productId).orElseThrow(this::missing);
        require(e.getAvailableQuantity() >= r.quantity(), "Insufficient stock");
        e.setAvailableQuantity(e.getAvailableQuantity() - r.quantity());
        e.setReservedQuantity(e.getReservedQuantity() + r.quantity());
        var hold = new Reservation();
        hold.setOrderId(r.orderId());
        hold.setProductId(productId);
        hold.setQuantity(r.quantity());
        hold.setStatus(Status.RESERVED);
        return InventoryMapper.view(reservations.saveAndFlush(hold));
    }

    public ReservationResponse release(Long productId, Long orderId) {
        var e = repository.findLockedByProductId(productId).orElseThrow(this::missing);
        var hold =
                reservations.findByOrderIdAndProductId(orderId, productId).orElseThrow(this::missing);
        require(hold.getStatus() == Status.RESERVED, "Reservation already closed");
        e.setReservedQuantity(e.getReservedQuantity() - hold.getQuantity());
        e.setAvailableQuantity(e.getAvailableQuantity() + hold.getQuantity());
        hold.setStatus(Status.RELEASED);
        return InventoryMapper.view(reservations.saveAndFlush(hold));
    }

    public ReservationResponse confirm(Long productId, Long orderId) {
        var e = repository.findLockedByProductId(productId).orElseThrow(this::missing);
        var hold =
                reservations.findByOrderIdAndProductId(orderId, productId).orElseThrow(this::missing);
        require(hold.getStatus() == Status.RESERVED, "Reservation already closed");
        e.setReservedQuantity(e.getReservedQuantity() - hold.getQuantity());
        hold.setStatus(Status.CONFIRMED);
        return InventoryMapper.view(reservations.saveAndFlush(hold));
    }

    public InventoryResponse create(InventoryRequest r) {
        var e = new Inventory();
        e.setProductId(r.productId());
        e.setAvailableQuantity(r.availableQuantity());
        e.setReservedQuantity(0);
        repository.saveAndFlush(e);
        log.info("Created Inventory {}", e.getId());
        repository.flush();
        return InventoryMapper.view(e);
    }

    @Transactional
    public void reserve(OrderCreatedEvent event) {

        log.info("Starting inventory reservation for order: {}",
                event.getOrderId());

        if (event.getProductId() == null ||
                event.getProductId().isEmpty()) {
            throw new IllegalArgumentException("Product list cannot be empty");
        }

        // Step 1: Validate all products and stock first
        List<Inventory> inventories = new ArrayList<>();

        for (Long productId : event.getProductId()) {

            Inventory inventory = repository
                    .findLockedByProductId(productId)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Inventory not found for product: " + productId
                            )
                    );

            if (inventory.getAvailableQuantity() < event.getQuantity()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock for product: " + productId
                );
            }

            inventories.add(inventory);
        }

        // Step 2: Reserve stock for all products
        for (Inventory inventory : inventories) {

            inventory.setAvailableQuantity(
                    inventory.getAvailableQuantity() - event.getQuantity()
            );

            inventory.setReservedQuantity(
                    inventory.getReservedQuantity() + event.getQuantity()
            );

            repository.save(inventory);

            // Save reservation history
            Reservation reservation = new Reservation();

            reservation.setOrderId(event.getOrderId());
            reservation.setProductId(inventory.getProductId());
            reservation.setQuantity(event.getQuantity());
            reservation.setStatus(Status.RESERVED);

            reservations.save(reservation);
        }

        repository.flush();
        reservations.flush();

        // Step 3: Publish ONE event after all products are reserved
        InventoryReservedEvent reservedEvent =
                new InventoryReservedEvent(
                        event.getOrderId(),
                        event.getProductId(),
                        event.getQuantity(),
                        event.getAmount(),
                        "RESERVED"
                );

        publishInventoryReserved(reservedEvent);

        log.info("Inventory successfully reserved for order: {}",
                event.getOrderId());
    }

    private void publishInventoryReserved(
            InventoryReservedEvent event) {

        try {

            kafkaTemplate.send(
                    "inventory-reserved",
                    event.getOrderId().toString(),
                    event
            );
            log.info("Inventory event successfully created");
        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to publish inventory event", e
            );
        }
    }

}