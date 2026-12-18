package com.shop.shipping.mapper;






import com.shop.shipping.dto.ShipmentResponse;
import com.shop.shipping.entity.Shipment;

public final class ShipmentMapper {
  private ShipmentMapper() {}

  public static ShipmentResponse view(Shipment e) {
    return new ShipmentResponse(
        e.getId(),
        e.getOrderId(),
        e.getShippingAddress(),
        e.getTrackingNumber(),
        e.getStatus(),
        e.getCreatedAt(),
        e.getUpdatedAt());
  }
}
