package com.flashsale.inventory_booking_service.repository;

import com.flashsale.inventory_booking_service.entity.Booking;
import com.flashsale.inventory_booking_service.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {

    List<Booking> findByUserId(UUID userId);

    Optional<Booking> findByIdAndUserId(UUID id, UUID userId);


    @Query("""
        SELECT b FROM Booking b 
        WHERE b.status = :status 
          AND b.expiresAt <= :now
    """)
    List<Booking> findAllExpiredBookings(@Param("status") BookingStatus status, @Param("now") LocalDateTime now);
}