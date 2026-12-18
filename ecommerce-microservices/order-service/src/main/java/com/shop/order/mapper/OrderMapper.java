package com.shop.order.mapper;






import com.shop.order.dto.OrderItemResponse;
import com.shop.order.dto.OrderResponse;
import com.shop.order.entity.Order;
import com.shop.order.entity.OrderItem;

public final class OrderMapper {
  private OrderMapper() {}

  public static OrderResponse view(Order e) {
    return new OrderResponse(
        e.getId(),
        e.getCustomerId(),
        e.getTotalAmount(),
        e.getStatus(),
        e.getCreatedAt(),
        e.getUpdatedAt(),
        e.getItems().stream().map(OrderMapper::view).toList());
  }

  public static OrderItemResponse view(OrderItem e) {
    return new OrderItemResponse(
        e.getId(),
        e.getOrderId(),
        e.getProductId(),
        e.getProductNameSnapshot(),
        e.getQuantity(),
        e.getUnitPrice(),
        e.getTotalPrice());
  }
}
