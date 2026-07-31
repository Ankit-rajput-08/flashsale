package com.flashsale.inventory_booking_service.enums;

public enum PaymentStatus {
    INITIATED,  // Payment gateway session created
    SUCCESS,    // Payment processed by gateway
    FAILED,     // Gateway declined transaction
    REFUNDED    // Refund issued
}