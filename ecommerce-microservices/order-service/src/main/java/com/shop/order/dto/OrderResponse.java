package com.shop.order.dto;

import com.shop.order.enums.Status;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
    Long id,
    Long customerId,
    BigDecimal totalAmount,
    Status status,
    Instant createdAt,
    Instant updatedAt,
    List<OrderItemResponse> items) {}
