package com.shop.order.service;

import com.shop.order.dto.OrderRequest;
import com.shop.order.dto.OrderResponse;
import com.shop.order.dto.StatusRequest;
import com.shop.order.entity.Order;
import com.shop.order.entity.OrderItem;
import com.shop.order.enums.Status;
import com.shop.order.events.OrderCreatedEvent;
import com.shop.order.mapper.OrderMapper;
import com.shop.order.repository.OrderItemRepository;
import com.shop.order.repository.OrderRepository;

import java.math.BigDecimal;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@Transactional
public class OrderService {
    private final OrderRepository repository;
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
    private final OrderItemRepository lines;

    @Autowired
    public OrderService(OrderRepository repository,
                        OrderItemRepository lines,
                        KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.repository = repository;
        this.lines = lines;
    }

    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
    }

    private void require(boolean valid, String message) {
        if (!valid) throw new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id) {
        var e = repository.findById(id).orElseThrow(this::missing);
        return OrderMapper.view(e);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> list(Long customerId, Pageable page) {
        return (customerId == null
                ? repository.findAll(page)
                : repository.findByCustomerId(customerId, page))
                .map(OrderMapper::view);
    }

    private OrderResponse transition(Long id, Status next) {
        var e = repository.findLockedById(id).orElseThrow(this::missing);
        boolean abort = next == Status.CANCELLED || next == Status.FAILED;
        boolean allowed =
                switch (e.getStatus()) {
                    case PENDING -> next == Status.INVENTORY_RESERVED || abort;
                    case INVENTORY_RESERVED -> next == Status.PAYMENT_COMPLETED || abort;
                    case PAYMENT_COMPLETED -> next == Status.CONFIRMED || abort;
                    default -> false;
                };
        require(allowed, "Invalid transition from " + e.getStatus() + " to " + next);
        e.setStatus(next);
        repository.flush();
        return OrderMapper.view(e);
    }

    public OrderResponse status(Long id, StatusRequest r) {
        return transition(id, r.status());
    }

    public OrderResponse cancel(Long id) {
        return transition(id, Status.CANCELLED);
    }

    public OrderResponse create(OrderRequest r) {
        var e = new Order();
        e.setCustomerId(r.customerId());
        e.setStatus(Status.PENDING);
        var items =
                r.items().stream()
                        .map(
                                input -> {
                                    var line = new OrderItem();
                                    line.setProductId(input.productId());
                                    line.setProductNameSnapshot(input.productNameSnapshot());
                                    line.setQuantity(input.quantity());
                                    line.setUnitPrice(input.unitPrice());
                                    line.setTotalPrice(
                                            input.unitPrice().multiply(BigDecimal.valueOf(input.quantity())));
                                    return line;
                                })
                        .toList();
        e.setTotalAmount(
                items.stream().map(OrderItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
        repository.save(e);
        items.forEach(line -> line.setOrderId(e.getId()));
        e.setItems(lines.saveAll(items));
        Order order = repository.saveAndFlush(e);
        log.info("Created Order {}", e.getId());
        repository.flush();
        OrderCreatedEvent event = new OrderCreatedEvent(
                order.getId(),
                order.getCustomerId(),
                items.stream().map(OrderItem::getProductId).toList(),
                items.size(),
                items.stream().map(OrderItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add)
                );
        this.event(event);
        return OrderMapper.view(e);
    }

    private void event(OrderCreatedEvent event){
        kafkaTemplate.send(
                "order-created",
                event.getOrderId().toString(),
                event
        );
        log.info("-------Event created successfully-------");
    }
}
