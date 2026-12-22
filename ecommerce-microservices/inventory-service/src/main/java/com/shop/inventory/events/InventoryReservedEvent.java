package com.shop.inventory.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class InventoryReservedEvent {
    private Long orderId;
    private List<Long> productIds;
    private Integer quantity;
    public BigDecimal amount;
    private String status;
}
