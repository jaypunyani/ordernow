package com.shop.customer.mapper;






import com.shop.customer.dto.CustomerResponse;
import com.shop.customer.entity.Customer;

public final class CustomerMapper {
  private CustomerMapper() {}

  public static CustomerResponse view(Customer e) {
    return new CustomerResponse(
        e.getId(),
        e.getFirstName(),
        e.getLastName(),
        e.getEmail(),
        e.getPhoneNumber(),
        e.getAddress(),
        e.getStatus(),
        e.getCreatedAt(),
        e.getUpdatedAt());
  }
}
