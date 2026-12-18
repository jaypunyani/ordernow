package com.shop.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductRequest(
    @NotBlank @Size(max = 255) String name,
    @NotBlank @Size(max = 255) String sku,
    @Size(max = 255) String description,
    @NotBlank @Size(max = 255) String category,
    @NotNull @DecimalMin("0") @Digits(integer = 12, fraction = 2) BigDecimal price) {}
