package com.flashsale.inventory_booking_service.dtos;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class FlashSaleDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CreateEventRequest {
        @NotNull(message = "Product ID is required")
        private UUID productId;

        @NotNull(message = "Sale price is required")
        @Positive(message = "Sale price must be positive")
        private BigDecimal salePrice;

        @NotNull(message = "Start time is required")
        private LocalDateTime startTime;

        @NotNull(message = "End time is required")
        private LocalDateTime endTime;

        @NotNull(message = "Total allocated stock is required")
        @Min(value = 1, message = "Stock must be at least 1")
        private Integer totalStock;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EventResponse {
        private UUID eventId;
        private UUID productId;
        private String productName;
        private BigDecimal originalPrice;
        private BigDecimal salePrice;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Boolean active;
    }
}