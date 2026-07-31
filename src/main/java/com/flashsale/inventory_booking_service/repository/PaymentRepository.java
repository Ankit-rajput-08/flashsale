package com.flashsale.inventory_booking_service.repository;

import com.flashsale.inventory_booking_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    List<Payment> findByUserId(UUID userId);

    Optional<Payment> findByOrderId(UUID orderId);

    Optional<Payment> findByTransactionReference(String transactionReference);
}