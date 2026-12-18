package com.shop.order.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
    Long id,
    Long orderId,
    Long productId,
    String productNameSnapshot,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal totalPrice) {}
