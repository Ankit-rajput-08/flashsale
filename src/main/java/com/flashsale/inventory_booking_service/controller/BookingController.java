package com.flashsale.inventory_booking_service.controller;

import com.flashsale.inventory_booking_service.dtos.BookingDTOs;
import com.flashsale.inventory_booking_service.repository.UserRepository;
import com.flashsale.inventory_booking_service.services.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<BookingDTOs.Response> createBooking(
            Authentication authentication,
            @RequestBody BookingDTOs.Request request) {
        UUID userId = extractUserIdFromAuth(authentication);
        BookingDTOs.Response response = bookingService.createBooking(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<List<BookingDTOs.Response>> getUserBookings(Authentication authentication) {
        UUID userId = extractUserIdFromAuth(authentication);
        return ResponseEntity.ok(bookingService.getUserBookings(userId));
    }

    @DeleteMapping("/{bookingId}")
    public ResponseEntity<Void> cancelBooking(
            Authentication authentication,
            @PathVariable UUID bookingId) {
        UUID userId = extractUserIdFromAuth(authentication);
        bookingService.cancelBooking(userId, bookingId);
        return ResponseEntity.noContent().build();
    }

    private UUID extractUserIdFromAuth(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("User is not authenticated");
        }
        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }
}