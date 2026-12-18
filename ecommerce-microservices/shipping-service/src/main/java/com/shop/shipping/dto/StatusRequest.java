package com.shop.shipping.dto;


import com.shop.shipping.enums.Status;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull Status status) {}
