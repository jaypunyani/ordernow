package com.shop.inventory.mapper;






import com.shop.inventory.dto.InventoryResponse;
import com.shop.inventory.dto.ReservationResponse;
import com.shop.inventory.entity.Inventory;
import com.shop.inventory.entity.Reservation;

public final class InventoryMapper {
  private InventoryMapper() {}

  public static InventoryResponse view(Inventory e) {
    return new InventoryResponse(
        e.getId(),
        e.getProductId(),
        e.getAvailableQuantity(),
        e.getReservedQuantity(),
        e.getVersion(),
        e.getCreatedAt(),
        e.getUpdatedAt());
  }

  public static ReservationResponse view(Reservation e) {
    return new ReservationResponse(
        e.getId(),
        e.getOrderId(),
        e.getProductId(),
        e.getQuantity(),
        e.getStatus(),
        e.getCreatedAt(),
        e.getUpdatedAt());
  }
}
