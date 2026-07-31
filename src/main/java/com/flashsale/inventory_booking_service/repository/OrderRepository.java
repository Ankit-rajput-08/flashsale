package com.flashsale.inventory_booking_service.repository;

import com.flashsale.inventory_booking_service.entity.Order;
import com.flashsale.inventory_booking_service.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findByUserId(UUID userId);

    Optional<Order> findByBookingId(UUID bookingId);

    boolean existsByBookingId(UUID bookingId);
    Optional<Order> findByIdAndUserId(UUID id, UUID userId);
    List<Order> findByStatus(OrderStatus status);
}