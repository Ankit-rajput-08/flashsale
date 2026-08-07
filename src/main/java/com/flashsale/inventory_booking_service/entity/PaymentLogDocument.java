package com.flashsale.inventory_booking_service.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.UUID;

@Document(collection = "payment_logs")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentLogDocument {

    @Id
    private String id;
    private UUID orderId;
    private String gatewayName;
    private String rawPayload;
    private String transactionRef;
    private String eventType;
    private LocalDateTime timestamp;
}