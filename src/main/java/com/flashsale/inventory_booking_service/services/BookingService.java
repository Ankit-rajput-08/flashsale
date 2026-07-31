package com.flashsale.inventory_booking_service.services;

import com.flashsale.inventory_booking_service.dtos.BookingDTOs;
import com.flashsale.inventory_booking_service.entity.Booking;
import com.flashsale.inventory_booking_service.entity.Product;
import com.flashsale.inventory_booking_service.enums.BookingStatus;
import com.flashsale.inventory_booking_service.repository.BookingRepository;
import com.flashsale.inventory_booking_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final RedissonClient redissonClient;

    private static final int BOOKING_EXPIRATION_MINUTES = 10;

    @Transactional
    public BookingDTOs.Response createBooking(UUID userId, BookingDTOs.Request request) {
        log.info("[BookingService] Initiating booking. User ID: {}, Product ID: {}, Requested Qty: {}",
                userId, request.getProductId(), request.getQuantity());

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + request.getProductId()));

        // 🚀 REDISSON DISTRIBUTED LOCK FOR INVENTORY RESERVATION
        String lockKey = "lock:product:" + product.getId();
        RLock lock = redissonClient.getLock(lockKey);
        boolean isReserved = false;

        try {
            // Wait up to 3 seconds to acquire lock, hold for 5 seconds max
            boolean isAcquired = lock.tryLock(3, 5, TimeUnit.SECONDS);
            if (!isAcquired) {
                log.warn("[BookingService] High traffic - Failed to acquire distributed lock for Product ID: {}", product.getId());
                throw new IllegalStateException("High demand! Please try again in a moment.");
            }

            log.info("[BookingService] Acquired distributed lock for Product ID: {}", product.getId());
            isReserved = inventoryService.reserveStock(product.getId(), request.getQuantity());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("[BookingService] Interrupted while acquiring lock for Product ID: {}", product.getId(), e);
            throw new RuntimeException("Server error during stock reservation. Please try again.");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("[BookingService] Released distributed lock for Product ID: {}", product.getId());
            }
        }

        if (!isReserved) {
            throw new IllegalStateException("Product is out of stock or requested quantity unavailable.");
        }

        LocalDateTime now = LocalDateTime.now();
        Booking booking = Booking.builder()
                .userId(userId)
                .product(product)
                .quantity(request.getQuantity())
                .status(BookingStatus.PENDING)
                .createdAt(now)
                .expiresAt(now.plusMinutes(BOOKING_EXPIRATION_MINUTES))
                .build();

        Booking savedBooking = bookingRepository.save(booking);
        log.info("Booking created successfully. Booking ID: {}, User ID: {}, Expires At: {}",
                savedBooking.getId(), userId, savedBooking.getExpiresAt());

        return mapToResponse(savedBooking);
    }

    @Transactional
    public void cancelBooking(UUID userId, UUID bookingId) {
        log.info("[BookingService] Request to cancel booking ID: {} by User ID: {}", bookingId, userId);
        Booking booking = bookingRepository.findByIdAndUserId(bookingId, userId)
                .orElseThrow(() -> new RuntimeException("Booking not found for ID: " + bookingId));

        if (booking.getStatus() != BookingStatus.PENDING) {
            log.warn("[BookingService] Cancellation rejected - Booking ID: {} has status: {}", bookingId, booking.getStatus());
            throw new IllegalStateException("Only PENDING bookings can be cancelled.");
        }

        inventoryService.releaseStock(booking.getProduct().getId(), booking.getQuantity());

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
        log.info("Booking ID: {} cancelled by User ID: {}. Stock released.", bookingId, userId);
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void processExpiredBookings() {
        log.debug("[BookingService] Scheduled cleanup running to check for expired bookings...");
        LocalDateTime now = LocalDateTime.now();
        List<Booking> expiredBookings = bookingRepository.findAllExpiredBookings(BookingStatus.PENDING, now);

        if (expiredBookings.isEmpty()) {
            log.debug("[BookingService] No expired bookings found");
            return;
        }

        log.info("Found {} expired booking(s) to cleanup.", expiredBookings.size());

        for (Booking booking : expiredBookings) {
            log.info("[BookingService] Processing expiration for Booking ID: {}, User ID: {}", booking.getId(), booking.getUserId());
            booking.setStatus(BookingStatus.EXPIRED);
            inventoryService.releaseStock(booking.getProduct().getId(), booking.getQuantity());
            bookingRepository.save(booking);
            log.info("Expired Booking ID: {} marked EXPIRED and stock released.", booking.getId());
        }
    }

    @Transactional(readOnly = true)
    public List<BookingDTOs.Response> getUserBookings(UUID userId) {
        log.debug("[BookingService] Fetching all bookings for User ID: {}", userId);
        return bookingRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    private BookingDTOs.Response mapToResponse(Booking booking) {
        return BookingDTOs.Response.builder()
                .bookingId(booking.getId())
                .userId(booking.getUserId())
                .productId(booking.getProduct().getId())
                .productName(booking.getProduct().getName())
                .quantity(booking.getQuantity())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .expiresAt(booking.getExpiresAt())
                .build();
    }
}