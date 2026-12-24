package com.fitness.EventService.controller;

import com.fitness.EventService.dto.request.EventBookingPaymentUpdate;
import com.fitness.EventService.dto.response.EventBookingDetails;
import com.fitness.EventService.service.EventBookingService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/bookings")
@RequiredArgsConstructor
public class InternalBookingController {

    private final EventBookingService bookingService;

    @Value("${internal.api.secret}")
    private String internalSecret;

    private void validateSecret(String secret) {

        if (secret == null || !java.security.MessageDigest.isEqual(
                internalSecret.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                secret.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "Invalid internal service credentials"
            );
        }
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<EventBookingDetails> getBooking(
            @PathVariable String bookingId,
            @RequestHeader("X-Internal-Secret") String secret) {

        validateSecret(secret);

        return ResponseEntity.ok(
                bookingService.getBookingForPayment(bookingId)
        );
    }

    @PostMapping("/confirm-payment")
    public ResponseEntity<Void> confirmPayment(
            @RequestHeader("X-Internal-Secret") String secret,
            @RequestBody EventBookingPaymentUpdate request) {

        validateSecret(secret);

        bookingService.confirmPayment(
                request.getBookingId(),
                request.getUserId(),
                request.getPaymentId(),
                request.getRazorpayPaymentId()
        );

        return ResponseEntity.ok().build();
    }
}