package com.flashsale.inventory_booking_service.dtos;

import com.flashsale.inventory_booking_service.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class OrderDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CheckoutRequest {
        @NotNull(message = "Booking ID is required")
        private UUID bookingId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private UUID orderId;
        private UUID bookingId;
        private BigDecimal totalAmount;
        private OrderStatus status;
        private LocalDateTime createdAt;
    }
}