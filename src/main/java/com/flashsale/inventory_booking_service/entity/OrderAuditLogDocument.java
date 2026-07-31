package com.flashsale.inventory_booking_service.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.UUID;

@Document(collection = "order_audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAuditLogDocument {

    @Id
    private String id;
    private UUID orderId;
    private String previousStatus;
    private String newStatus;
    private String changedBy;
    private String remarks;
    private LocalDateTime timestamp;
}