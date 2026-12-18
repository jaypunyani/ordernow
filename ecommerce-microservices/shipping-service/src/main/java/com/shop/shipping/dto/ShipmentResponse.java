package com.shop.shipping.dto;

import com.shop.shipping.enums.Status;
import java.time.Instant;

public record ShipmentResponse(
    Long id,
    Long orderId,
    String shippingAddress,
    String trackingNumber,
    Status status,
    Instant createdAt,
    Instant updatedAt) {}
