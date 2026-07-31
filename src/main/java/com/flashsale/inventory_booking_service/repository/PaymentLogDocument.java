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
    private String rawPayload;      // Complete JSON body received from Webhook
    private String transactionRef;
    private String eventType;       // e.g., PAYMENT_INTENT_SUCCESS, PAYMENT_FAILED
    private LocalDateTime timestamp;
}