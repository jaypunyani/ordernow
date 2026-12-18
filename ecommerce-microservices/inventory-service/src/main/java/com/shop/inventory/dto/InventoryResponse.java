package com.shop.inventory.dto;

import java.time.Instant;

public record InventoryResponse(
    Long id,
    Long productId,
    Integer availableQuantity,
    Integer reservedQuantity,
    Long version,
    Instant createdAt,
    Instant updatedAt) {}
