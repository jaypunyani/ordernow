package com.shop.order.dto;


import com.shop.order.enums.Status;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull Status status) {}
