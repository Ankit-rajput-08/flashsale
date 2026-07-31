package com.flashsale.inventory_booking_service.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "userName is required")
    @Size(min = 3, max = 30, message = "userName must be between 3 and 30 characters")
    String userName,

    @NotBlank(message = "email is required")
    @Email(message = "email format is invalid")
    String email,

    @NotBlank(message = "password is required")
    @Size(min = 6, message = "password must be at least 6 characters")
    String password
) {}