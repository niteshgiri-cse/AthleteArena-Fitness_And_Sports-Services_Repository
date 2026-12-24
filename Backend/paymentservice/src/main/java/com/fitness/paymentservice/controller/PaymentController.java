package com.fitness.paymentservice.controller;

import com.fitness.paymentservice.dto.request.CreatePaymentRequest;
import com.fitness.paymentservice.dto.request.VerifyPaymentRequest;
import com.fitness.paymentservice.dto.response.PaymentOrderResponse;
import com.fitness.paymentservice.service.PaymentService;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/orders")
    public ResponseEntity<PaymentOrderResponse> createOrder(
            @Valid @RequestBody CreatePaymentRequest request,
            JwtAuthenticationToken authentication) {

        String userId = authentication.getToken().getSubject();

        return ResponseEntity.ok(
                paymentService.createOrder(request, userId)
        );
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(
            @Valid @RequestBody VerifyPaymentRequest request,
            JwtAuthenticationToken authentication) {

        String userId = authentication.getToken().getSubject();

        paymentService.verifyPayment(request, userId);

        return ResponseEntity.ok("Payment verified successfully");
    }
}
