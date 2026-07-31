package com.flashsale.inventory_booking_service.dtos.response;

public record AuthResponse(
    String token,
    UserResponse user
) {}