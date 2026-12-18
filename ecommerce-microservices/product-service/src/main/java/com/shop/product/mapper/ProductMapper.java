package com.shop.product.mapper;






import com.shop.product.dto.ProductResponse;
import com.shop.product.entity.Product;

public final class ProductMapper {
  private ProductMapper() {}

  public static ProductResponse view(Product e) {
    return new ProductResponse(
        e.getId(),
        e.getName(),
        e.getSku(),
        e.getDescription(),
        e.getCategory(),
        e.getPrice(),
        e.getStatus(),
        e.getCreatedAt(),
        e.getUpdatedAt());
  }
}
