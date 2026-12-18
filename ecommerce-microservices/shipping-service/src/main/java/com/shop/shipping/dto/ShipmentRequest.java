package com.shop.shipping.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ShipmentRequest(
    @NotNull @Positive Long orderId,
    @NotBlank @Size(max = 255) String shippingAddress,
    boolean simulateFailure) {}
