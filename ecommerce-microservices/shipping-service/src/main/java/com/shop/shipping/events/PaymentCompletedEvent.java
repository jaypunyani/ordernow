package com.shop.shipping.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class PaymentCompletedEvent {
    private Long orderId;
    private String transactionId;
    private Double amount;
    private String paymentStatus;
}
