package com.flashsale.inventory_booking_service.services;

import com.flashsale.inventory_booking_service.config.KafkaTopicConfig;

import com.flashsale.inventory_booking_service.dtos.OrderCreatedEvent;
import com.flashsale.inventory_booking_service.dtos.PaymentDTOs;
import com.flashsale.inventory_booking_service.entity.Order;
import com.flashsale.inventory_booking_service.entity.Payment;
import com.flashsale.inventory_booking_service.enums.OrderStatus;
import com.flashsale.inventory_booking_service.enums.PaymentStatus;
import com.flashsale.inventory_booking_service.repository.OrderRepository;
import com.flashsale.inventory_booking_service.repository.PaymentRepository;
import com.flashsale.inventory_booking_service.repository.PaymentLogMongoRepository;
import com.flashsale.inventory_booking_service.repository.OrderAuditLogMongoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.flashsale.inventory_booking_service.entity.PaymentLogDocument;
import com.flashsale.inventory_booking_service.document.OrderAuditLogDocument;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;

    private final PaymentLogMongoRepository paymentLogMongoRepository;
    private final OrderAuditLogMongoRepository orderAuditLogMongoRepository;
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    @Transactional
    public PaymentDTOs.Response initiatePayment(UUID userId, PaymentDTOs.InitiateRequest request) {
        log.info("[PaymentService] Initiating payment for Order ID: {} by User ID: {}", request.getOrderId(), userId);

        Order order = orderRepository.findByIdAndUserId(request.getOrderId(), userId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + request.getOrderId()));

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Order is not in PENDING_PAYMENT status. Current status: " + order.getStatus());
        }

        // Check if a payment transaction was already initiated for this order
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseGet(() -> Payment.builder()
                        .orderId(order.getId())
                        .userId(userId)
                        .amount(order.getTotalAmount())
                        .paymentMethod(request.getPaymentMethod())
                        .status(PaymentStatus.INITIATED)
                        .build());

        // Update details if re-attempting
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(PaymentStatus.INITIATED);
        payment.setTransactionReference("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        Payment savedPayment = paymentRepository.save(payment);

        // MongoDB Log: Record state transition
        logOrderAudit(order.getId(), OrderStatus.PENDING_PAYMENT.name(), OrderStatus.PENDING_PAYMENT.name(), 
                "User initiated payment using " + request.getPaymentMethod());

        return mapToResponse(savedPayment);
    }

    /**
     * 2. Process Webhook / Callback from Payment Gateway
     */
    @Transactional
    public PaymentDTOs.Response processPaymentCallback(
            String transactionRef, 
            String userEmail, 
            PaymentDTOs.CallbackRequest callback, 
            String rawJsonPayload) {

        log.info("[PaymentService] Received gateway callback for Txn Ref: {}, Success: {}", transactionRef, callback.isSuccess());

        Payment payment = paymentRepository.findByTransactionReference(transactionRef)
                .orElseThrow(() -> new RuntimeException("Payment record not found for transaction: " + transactionRef));

        Order order = orderRepository.findById(payment.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + payment.getOrderId()));

        // Save raw gateway payload into MongoDB for audit & debugging
        logPaymentRawPayload(order.getId(), transactionRef, callback.isSuccess() ? "PAYMENT_SUCCESS" : "PAYMENT_FAILED", rawJsonPayload);

        String previousOrderStatus = order.getStatus().name();

        if (callback.isSuccess()) {
            // --- PAYMENT SUCCESS FLOW ---
            payment.setStatus(PaymentStatus.SUCCESS);
            order.setStatus(OrderStatus.PAID);

            paymentRepository.save(payment);
            Order savedOrder = orderRepository.save(order);

            // Mongo Audit Log
            logOrderAudit(order.getId(), previousOrderStatus, OrderStatus.PAID.name(), "Payment successfully processed.");

            // Kafka Event: Publish to trigger async email notification
            OrderCreatedEvent event = new OrderCreatedEvent(
                    savedOrder.getId(),
                    userEmail,
                    savedOrder.getBooking().getProduct().getId(),
                    savedOrder.getBooking().getQuantity(),
                    savedOrder.getTotalAmount()
            );

            kafkaTemplate.send(KafkaTopicConfig.ORDER_CREATED_TOPIC, savedOrder.getId().toString(), event);
            log.info("[PaymentService] Published OrderCreatedEvent to Kafka for Order ID: {}", savedOrder.getId());

        } else {
            // --- PAYMENT FAILURE FLOW ---
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(callback.getFailureReason());
            order.setStatus(OrderStatus.FAILED);

            paymentRepository.save(payment);
            orderRepository.save(order);

            // Release reserved stock back to MySQL Inventory
            inventoryService.releaseStock(
                    order.getBooking().getProduct().getId(), 
                    order.getBooking().getQuantity()
            );

            // Mongo Audit Log
            logOrderAudit(order.getId(), previousOrderStatus, OrderStatus.FAILED.name(), 
                    "Payment failed: " + callback.getFailureReason() + ". Stock released.");

            log.warn("[PaymentService] Payment failed for Order ID: {}. Released stock for product ID: {}", 
                    order.getId(), order.getBooking().getProduct().getId());
        }

        return mapToResponse(payment);
    }

    // --- HELPER METHODS FOR MONGO LOGGING ---

    private void logPaymentRawPayload(UUID orderId, String txnRef, String eventType, String rawPayload) {
        try {
            PaymentLogDocument logDoc = PaymentLogDocument.builder()
                    .orderId(orderId)
                    .gatewayName("MOCK_GATEWAY")
                    .transactionRef(txnRef)
                    .eventType(eventType)
                    .rawPayload(rawPayload)
                    .timestamp(LocalDateTime.now())
                    .build();
            paymentLogMongoRepository.save(logDoc);
            log.debug("[PaymentService] Saved raw gateway log to MongoDB for Txn Ref: {}", txnRef);
        } catch (Exception e) {
            log.error("[PaymentService] Failed to save raw payload to MongoDB: {}", e.getMessage());
        }
    }

    private void logOrderAudit(UUID orderId, String prevStatus, String newStatus, String remarks) {
        try {
            OrderAuditLogDocument auditDoc = OrderAuditLogDocument.builder()
                    .orderId(orderId)
                    .previousStatus(prevStatus)
                    .newStatus(newStatus)
                    .changedBy("SYSTEM_PAYMENT_SERVICE")
                    .remarks(remarks)
                    .timestamp(LocalDateTime.now())
                    .build();
            orderAuditLogMongoRepository.save(auditDoc);
            log.debug("[PaymentService] Saved order audit log to MongoDB for Order ID: {}", orderId);
        } catch (Exception e) {
            log.error("[PaymentService] Failed to save audit log to MongoDB: {}", e.getMessage());
        }
    }

    private PaymentDTOs.Response mapToResponse(Payment payment) {
        return PaymentDTOs.Response.builder()
                .paymentId(payment.getId())
                .orderId(payment.getOrderId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .transactionReference(payment.getTransactionReference())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}