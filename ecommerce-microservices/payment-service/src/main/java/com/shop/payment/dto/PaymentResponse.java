package com.shop.payment.dto;

import com.shop.payment.enums.PaymentMethod;
import com.shop.payment.enums.Status;
import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
    Long id,
    Long orderId,
    BigDecimal amount,
    PaymentMethod paymentMethod,
    String transactionReference,
    Status status,
    Instant createdAt,
    Instant updatedAt) {}
