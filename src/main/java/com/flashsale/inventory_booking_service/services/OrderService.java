package com.flashsale.inventory_booking_service.services;

import com.flashsale.inventory_booking_service.config.KafkaTopicConfig;
import com.flashsale.inventory_booking_service.dtos.OrderCreatedEvent;
import com.flashsale.inventory_booking_service.dtos.OrderDTOs;
import com.flashsale.inventory_booking_service.entity.Booking;
import com.flashsale.inventory_booking_service.entity.Order;
import com.flashsale.inventory_booking_service.enums.BookingStatus;
import com.flashsale.inventory_booking_service.enums.OrderStatus;
import com.flashsale.inventory_booking_service.repository.BookingRepository;
import com.flashsale.inventory_booking_service.repository.InventoryRepository;
import com.flashsale.inventory_booking_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final BookingRepository bookingRepository;
    private final InventoryRepository inventoryRepository;
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    @Transactional
    public OrderDTOs.Response checkoutBooking(UUID userId, String userEmail, OrderDTOs.CheckoutRequest request) {
        log.info("[OrderService] Processing checkout for Booking ID: {} by User ID: {}", request.getBookingId(), userId);
        Booking booking = bookingRepository.findByIdAndUserId(request.getBookingId(), userId)
                .orElseThrow(() -> new RuntimeException("Booking not found with ID: " + request.getBookingId()));

        if (booking.getStatus() != BookingStatus.PENDING) {
            log.warn("[OrderService] Checkout failed - Booking ID: {} is not PENDING (Current: {})", booking.getId(), booking.getStatus());
            throw new IllegalStateException("Booking is not in PENDING status. Current status: " + booking.getStatus());
        }

        if (LocalDateTime.now().isAfter(booking.getExpiresAt())) {
            log.warn("[OrderService] Checkout failed - Booking ID: {} expired at {}", booking.getId(), booking.getExpiresAt());
            booking.setStatus(BookingStatus.EXPIRED);
            bookingRepository.save(booking);
            throw new IllegalStateException("Booking has expired and cannot be checked out.");
        }

        if (orderRepository.existsByBookingId(booking.getId())) {
            log.error("[OrderService] Checkout failed - Order already exists for Booking ID: {}", booking.getId());
            throw new IllegalStateException("An order has already been created for this booking.");
        }

        BigDecimal unitPrice = booking.getProduct().getPrice();
        BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(booking.getQuantity()));

        int updatedRows = inventoryRepository.releaseStockAtomic(booking.getProduct().getId(), booking.getQuantity());
        if (updatedRows == 0) {
            log.warn("Could not deduct reserved stock for product ID: {}", booking.getProduct().getId());
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        Order order = Order.builder()
                .userId(userId)
                .booking(booking)
                .totalAmount(totalAmount)
                .status(OrderStatus.PAID)
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully. Order ID: {}, Amount: {}, User ID: {}",
                savedOrder.getId(), savedOrder.getTotalAmount(), userId);

        // 🚀 KAFKA EVENT PUBLISHING (Replaces synchronous sendOrderConfirmationMail)
        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getId(),
                userEmail,
                booking.getProduct().getId(),
                booking.getQuantity(),
                savedOrder.getTotalAmount()
        );

        kafkaTemplate.send(KafkaTopicConfig.ORDER_CREATED_TOPIC, savedOrder.getId().toString(), event);
        log.info("[OrderService] Published OrderCreatedEvent to Kafka for Order ID: {}", savedOrder.getId());

        return mapToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderDTOs.Response> getUserOrders(UUID userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderDTOs.Response getOrderById(UUID userId, UUID orderId) {
        log.debug("[OrderService] Fetching order ID: {} for User ID: {}", orderId, userId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));

        if (!order.getUserId().equals(userId)) {
            throw new SecurityException("Unauthorized access to order ID: " + orderId);
        }

        return mapToResponse(order);
    }

    private OrderDTOs.Response mapToResponse(Order order) {
        return OrderDTOs.Response.builder()
                .orderId(order.getId())
                .bookingId(order.getBooking().getId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }
}