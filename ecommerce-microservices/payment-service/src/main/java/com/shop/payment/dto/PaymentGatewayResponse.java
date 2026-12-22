package com.shop.payment.dto;

import com.shop.payment.enums.PaymentMethod;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentGatewayResponse {

    private String transactionId;
    private PaymentMethod paymentMethod;
    private String status;
}
