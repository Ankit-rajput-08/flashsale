package com.flashsale.inventory_booking_service.dtos.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String userName,
    String email,
    String role,
    LocalDateTime createdAt
) {}