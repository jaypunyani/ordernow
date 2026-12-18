package com.shop.customer.dto;

import com.shop.customer.enums.Status;
import java.time.Instant;

public record CustomerResponse(
    Long id,
    String firstName,
    String lastName,
    String email,
    String phoneNumber,
    String address,
    Status status,
    Instant createdAt,
    Instant updatedAt) {}
