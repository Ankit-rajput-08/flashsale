package com.flashsale.inventory_booking_service.repository;

import lombok.*;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentLogDocument {

    @Id
    private String id;
    private Long orderId;
    private String gatewayName;
    private String rawPayload;
    private String transactionRef;
    private String eventType;
    private LocalDateTime timestamp;
}