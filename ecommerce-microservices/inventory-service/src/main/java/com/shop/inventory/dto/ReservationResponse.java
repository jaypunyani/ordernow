package com.shop.inventory.dto;

import com.shop.inventory.enums.Status;
import java.time.Instant;

public record ReservationResponse(
    Long id,
    Long orderId,
    Long productId,
    Integer quantity,
    Status status,
    Instant createdAt,
    Instant updatedAt) {}
