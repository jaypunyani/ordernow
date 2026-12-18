package com.shop.product.dto;

import com.shop.product.enums.Status;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
    Long id,
    String name,
    String sku,
    String description,
    String category,
    BigDecimal price,
    Status status,
    Instant createdAt,
    Instant updatedAt) {}
