package com.flashsale.inventory_booking_service.dtos;

import com.flashsale.inventory_booking_service.enums.PaymentMethod;
import com.flashsale.inventory_booking_service.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class PaymentDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InitiateRequest {
        private UUID orderId;
        private PaymentMethod paymentMethod;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CallbackRequest {
        private String transactionReference;
        private boolean success;
        private String failureReason;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID paymentId;
        private UUID orderId;
        private BigDecimal amount;
        private PaymentStatus status;
        private PaymentMethod paymentMethod;
        private String transactionReference;
        private LocalDateTime createdAt;
    }
}