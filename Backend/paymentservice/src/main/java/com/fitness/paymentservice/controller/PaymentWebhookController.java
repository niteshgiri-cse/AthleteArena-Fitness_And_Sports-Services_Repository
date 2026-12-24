package com.fitness.paymentservice.controller;
import com.fitness.paymentservice.service.PaymentService;
import com.razorpay.Utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/payments/webhook")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private final PaymentService paymentService;

    @Value("${razorpay.webhook-secret}")
    private String webhookSecret;

    @PostMapping
    public ResponseEntity<Void> handleWebhook(
            @RequestBody String rawBody,
            @RequestHeader("X-Razorpay-Signature") String signature) {

        try {

            // Verify the original raw webhook body.
            Utils.verifyWebhookSignature(
                    rawBody,
                    signature,
                    webhookSecret
            );

            JSONObject payload = new JSONObject(rawBody);

            String event = payload.optString("event");

            if ("payment.captured".equals(event)) {

                String paymentId = payload
                        .getJSONObject("payload")
                        .getJSONObject("payment")
                        .getJSONObject("entity")
                        .getString("id");

                paymentService.handleCapturedPayment(paymentId);
            }

            return ResponseEntity.ok().build();

        } catch (Exception e) {

            log.error("Razorpay webhook verification/processing failed", e);

            return ResponseEntity.badRequest().build();
        }
    }
}