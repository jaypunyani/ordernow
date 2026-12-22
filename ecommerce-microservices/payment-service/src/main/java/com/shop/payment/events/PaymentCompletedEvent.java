package com.shop.payment.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PaymentCompletedEvent {
    private Long orderId;
    private String transactionId;
    private BigDecimal amount;
    private String paymentStatus;
}
