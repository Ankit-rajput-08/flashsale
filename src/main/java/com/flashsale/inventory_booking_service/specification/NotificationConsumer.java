package com.flashsale.inventory_booking_service.specification;

import com.flashsale.inventory_booking_service.config.KafkaTopicConfig;
import com.flashsale.inventory_booking_service.dtos.OrderCreatedEvent;
import com.flashsale.inventory_booking_service.services.MailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final MailService mailService;

    @KafkaListener(topics = KafkaTopicConfig.ORDER_CREATED_TOPIC, groupId = "flashsale-notification-group")
    public void handleOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("[Kafka Consumer] Received OrderCreatedEvent for Order ID: {} (Recipient: {})",
                event.getOrderId(), event.getUserEmail());

        try {
            mailService.sendOrderConfirmation(
                    event.getUserEmail(),
                    event.getOrderId().toString(),
                    event.getProductId(),
                    event.getQuantity(),
                    event.getTotalPrice()
            );
            log.info("[Kafka Consumer] Confirmation email successfully sent for Order ID: {}", event.getOrderId());
        } catch (Exception e) {
            log.error("[Kafka Consumer] Failed to send order confirmation email for Order ID {}: {}",
                    event.getOrderId(), e.getMessage(), e);
        }
    }
}