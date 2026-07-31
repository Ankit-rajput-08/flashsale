package com.flashsale.inventory_booking_service.dtos;

import com.flashsale.inventory_booking_service.enums.BookingStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

public class BookingDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotNull(message = "Product ID is required")
        private UUID productId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        @Max(value = 5, message = "Cannot book more than 5 items per transaction")
        private Integer quantity;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private UUID bookingId;
        private UUID userId;
        private UUID productId;
        private String productName;
        private Integer quantity;
        private BookingStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime expiresAt;
    }
}