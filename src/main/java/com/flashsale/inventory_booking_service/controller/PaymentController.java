package com.flashsale.inventory_booking_service.controller;

import com.flashsale.inventory_booking_service.dtos.PaymentDTOs;
import com.flashsale.inventory_booking_service.services.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;


    @PostMapping("/initiate")
    public ResponseEntity<PaymentDTOs.Response> initiatePayment(
            Authentication authentication,
            @RequestBody PaymentDTOs.InitiateRequest request) {

        UUID userId = extractUserIdFromAuth(authentication);
        PaymentDTOs.Response response = paymentService.initiatePayment(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PostMapping("/webhook/{transactionRef}")
    public ResponseEntity<PaymentDTOs.Response> processPaymentWebhook(
            Authentication authentication,
            @PathVariable String transactionRef,
            @RequestBody PaymentDTOs.CallbackRequest callbackRequest,
            @RequestAttribute(value = "rawBody", required = false) String rawJsonPayload) {

        log.info("[PaymentController] Received webhook for Transaction Ref: {}", transactionRef);

        String userEmail = extractUserEmailFromAuth(authentication);
        if (rawJsonPayload == null) {
            rawJsonPayload = callbackRequest.toString();
        }

        PaymentDTOs.Response response = paymentService.processPaymentCallback(
                transactionRef,
                userEmail,
                callbackRequest,
                rawJsonPayload
        );

        return ResponseEntity.ok(response);
    }

    private UUID extractUserIdFromAuth(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new SecurityException("User is not authenticated");
        }
        return UUID.fromString(authentication.getName());
    }

    private String extractUserEmailFromAuth(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "customer@flashsale.com";
        }
        return authentication.getName();
    }
}