package com.shop.payment.events;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentFailedEvent {

    private String orderId;
    private BigDecimal amount;
    private String status;
    private String reason;
}

