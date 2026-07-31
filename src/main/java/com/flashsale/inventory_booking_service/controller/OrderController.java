package com.flashsale.inventory_booking_service.controller;

import com.flashsale.inventory_booking_service.dtos.OrderDTOs;
import com.flashsale.inventory_booking_service.services.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<OrderDTOs.Response> checkoutBooking(
            Authentication authentication,
            @RequestBody OrderDTOs.CheckoutRequest request) {
        UUID userId = extractUserIdFromAuth(authentication);
        String userEmail = extractUserEmailFromAuth(authentication);

        OrderDTOs.Response response = orderService.checkoutBooking(userId, userEmail, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderDTOs.Response>> getUserOrders(Authentication authentication) {
        UUID userId = extractUserIdFromAuth(authentication);
        return ResponseEntity.ok(orderService.getUserOrders(userId));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDTOs.Response> getOrderById(
            Authentication authentication,
                @PathVariable UUID orderId) {
        UUID userId = extractUserIdFromAuth(authentication);
        return ResponseEntity.ok(orderService.getOrderById(userId, orderId));
    }

    private UUID extractUserIdFromAuth(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("User is not authenticated");
        }
        return UUID.fromString(authentication.getName());
    }

    private String extractUserEmailFromAuth(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("User is not authenticated");
        }

        return authentication.getName();
    }
}