package com.shop.inventory.consumer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class OrderCreatedEvent {
    private Long orderId;
    private Long customerId;
    private List<Long> productId;
    private Integer quantity;
    private BigDecimal amount;

}
