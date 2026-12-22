package com.shop.payment.service;

import com.shop.payment.dto.PaymentGatewayResponse;

import java.math.BigDecimal;

public interface PaymentGateway {
    PaymentGatewayResponse processPayment(
            String orderId,
            BigDecimal amount
    );
}
