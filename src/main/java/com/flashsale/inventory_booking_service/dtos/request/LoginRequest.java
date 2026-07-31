package com.flashsale.inventory_booking_service.dtos.request;

public record LoginRequest(
        String email,
        String password
) {}