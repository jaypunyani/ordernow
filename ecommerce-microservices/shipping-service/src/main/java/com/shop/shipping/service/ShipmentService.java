package com.shop.shipping.service;

import com.shop.shipping.dto.ShipmentRequest;
import com.shop.shipping.dto.ShipmentResponse;
import com.shop.shipping.dto.StatusRequest;
import com.shop.shipping.entity.Shipment;
import com.shop.shipping.enums.Status;
import com.shop.shipping.events.OrderCreatedEvent;
import com.shop.shipping.events.PaymentCompletedEvent;
import com.shop.shipping.mapper.ShipmentMapper;
import com.shop.shipping.repository.ShipmentRepository;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ShipmentService {
    private final ShipmentRepository repository;
    private final WebClient webClient;

    private final Map<Long, OrderCreatedEvent> orderEvents = new ConcurrentHashMap<>();

    private final Map<Long, PaymentCompletedEvent> paymentEvents = new ConcurrentHashMap<>();

    public void handleOrderEvent(OrderCreatedEvent event) {

        orderEvents.put(event.getOrderId(), event);

        createShipmentIfReady(event.getOrderId());
    }

    public void handlePaymentEvent(PaymentCompletedEvent event) {

        paymentEvents.put(event.getOrderId(), event);

        createShipmentIfReady(event.getOrderId());
    }

    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
    }

    private void require(boolean valid, String message) {
        if (!valid) throw new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse get(Long id) {
        var e = repository.findById(id).orElseThrow(this::missing);
        return ShipmentMapper.view(e);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse byOrder(Long orderId) {
        return ShipmentMapper.view(
                repository.findFirstByOrderIdOrderByIdDesc(orderId).orElseThrow(this::missing));
    }

    private ShipmentResponse transition(Long id, Status next) {
        var e = repository.findLockedById(id).orElseThrow(this::missing);
        boolean abort = next == Status.CANCELLED || next == Status.FAILED;
        boolean allowed =
                switch (e.getStatus()) {
                    case PENDING -> next == Status.CREATED || abort;
                    case CREATED -> next == Status.SHIPPED || abort;
                    case SHIPPED -> next == Status.DELIVERED;
                    default -> false;
                };
        require(allowed, "Invalid transition from " + e.getStatus() + " to " + next);
        e.setStatus(next);
        repository.flush();
        return ShipmentMapper.view(e);
    }

    public ShipmentResponse status(Long id, StatusRequest r) {
        return transition(id, r.status());
    }

    public ShipmentResponse cancel(Long id) {
        return transition(id, Status.CANCELLED);
    }

    public ShipmentResponse create(ShipmentRequest r) {
        var e = new Shipment();
        e.setOrderId(r.orderId());
        e.setShippingAddress(r.shippingAddress().strip());
        e.setTrackingNumber(UUID.randomUUID().toString());
        e.setStatus(r.simulateFailure() ? Status.FAILED : Status.CREATED);
        repository.saveAndFlush(e);
        log.info("Created Shipment {}", e.getId());
        repository.flush();
        return ShipmentMapper.view(e);
    }

    @Transactional
    public synchronized void createShipmentIfReady(Long orderId) {

        OrderCreatedEvent orderEvent = orderEvents.get(orderId);
        PaymentCompletedEvent paymentEvent = paymentEvents.get(orderId);

        if (orderEvent == null || paymentEvent == null) {
            log.info("Waiting for both events for order: {}", orderId);
            return;
        }

        if (!"SUCCESS".equalsIgnoreCase(
                paymentEvent.getPaymentStatus())) {

            log.warn("Payment not successful for order: {}", orderId);
            return;
        }

        if (repository.existsByOrderId(orderId)) {

            log.info("Shipment already exists for order: {}", orderId);

            orderEvents.remove(orderId);
            paymentEvents.remove(orderId);

            return;
        }

        String address = webClient.get()
                .uri("/{id}/address",
                        orderEvent.getCustomerId())
                .retrieve()
                .bodyToMono(String.class)
                .block();

        Shipment shipment = new Shipment();

        shipment.setOrderId(orderId);
        shipment.setShippingAddress(address);
        shipment.setTrackingNumber(
                UUID.randomUUID().toString());
        shipment.setStatus(Status.CREATED);

        repository.saveAndFlush(shipment);

        log.info("Shipment created successfully for order: {}", orderId);

        orderEvents.remove(orderId);
        paymentEvents.remove(orderId);
    }
}
