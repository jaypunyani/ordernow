package com.shop.payment.dto;

import com.shop.payment.enums.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PaymentRequest(
    @NotNull @Positive Long orderId,
    @NotNull @DecimalMin("0") @Digits(integer = 12, fraction = 2) @Positive BigDecimal amount,
    @NotNull PaymentMethod paymentMethod,
    boolean simulateFailure) {}
