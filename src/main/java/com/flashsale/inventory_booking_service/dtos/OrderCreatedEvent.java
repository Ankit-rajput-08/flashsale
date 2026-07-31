package com.flashsale.inventory_booking_service.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCreatedEvent {
    private UUID orderId;
    private String userEmail;
    private UUID productId;
    private Integer quantity;
    private BigDecimal totalPrice;

}