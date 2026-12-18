package com.shop.payment.mapper;






import com.shop.payment.dto.PaymentResponse;
import com.shop.payment.entity.Payment;

public final class PaymentMapper {
  private PaymentMapper() {}

  public static PaymentResponse view(Payment e) {
    return new PaymentResponse(
        e.getId(),
        e.getOrderId(),
        e.getAmount(),
        e.getPaymentMethod(),
        e.getTransactionReference(),
        e.getStatus(),
        e.getCreatedAt(),
        e.getUpdatedAt());
  }
}
