package com.fitness.paymentservice.impl;

import com.fitness.paymentservice.config.EventServiceClient;
import com.fitness.paymentservice.dto.request.CreatePaymentRequest;
import com.fitness.paymentservice.dto.request.EventBookingPaymentUpdate;
import com.fitness.paymentservice.dto.request.VerifyPaymentRequest;
import com.fitness.paymentservice.dto.response.EventBookingDetails;
import com.fitness.paymentservice.dto.response.PaymentOrderResponse;
import com.fitness.paymentservice.model.Payment;
import com.fitness.paymentservice.model.PaymentStatus;
import com.fitness.paymentservice.repository.PaymentRepository;
import com.fitness.paymentservice.service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final RazorpayClient razorpayClient;
    private final PaymentRepository paymentRepository;
    private final EventServiceClient eventServiceClient;

    @Value("${razorpay.key-id}")
    private String keyId;

    @Value("${razorpay.key-secret}")
    private String keySecret;

    @Override
    public PaymentOrderResponse createOrder(
            CreatePaymentRequest request,
            String userId) {

        EventBookingDetails booking =
                eventServiceClient.getBooking(request.getBookingId());

        if (booking == null ||
                !Objects.equals(booking.getUserId(), userId)) {
            throw new IllegalArgumentException("Invalid booking");
        }

        if (!"PENDING_PAYMENT".equals(booking.getStatus())) {
            throw new IllegalStateException(
                    "Booking is not awaiting payment"
            );
        }

        if (booking.getAmount() == null ||
                booking.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Invalid payment amount"
            );
        }

        // Reuse existing order for this booking.
        Payment existing = paymentRepository
                .findByBookingId(booking.getBookingId())
                .orElse(null);

        if (existing != null) {

            if (existing.getStatus() == PaymentStatus.SUCCESS) {
                throw new IllegalStateException(
                        "Payment already completed"
                );
            }

            if (existing.getStatus() == PaymentStatus.CREATED) {
                return toResponse(existing);
            }
        }

        try {

            long amountInPaise = booking.getAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(0, RoundingMode.UNNECESSARY)
                    .longValueExact();

            JSONObject orderRequest = new JSONObject();

            orderRequest.put("amount", amountInPaise);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", booking.getBookingId());

            JSONObject notes = new JSONObject();
            notes.put("bookingId", booking.getBookingId());
            notes.put("eventId", booking.getEventId());
            notes.put("userId", userId);

            orderRequest.put("notes", notes);

            Order order = razorpayClient.orders.create(orderRequest);

            Payment payment = Payment.builder()
                    .bookingId(booking.getBookingId())
                    .eventId(booking.getEventId())
                    .userId(userId)
                    .amount(booking.getAmount())
                    .currency("INR")
                    .razorpayOrderId(order.get("id"))
                    .status(PaymentStatus.CREATED)
                    .build();

            return toResponse(paymentRepository.save(payment));

        } catch (Exception e) {
            log.error("Razorpay order creation failed", e);
            throw new IllegalStateException(
                    "Unable to create payment order", e
            );
        }
    }

    @Override
    public void verifyPayment(
            VerifyPaymentRequest request,
            String userId) {

        Payment payment = paymentRepository
                .findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment order not found"));

        if (!Objects.equals(payment.getUserId(), userId)) {
            throw new IllegalArgumentException("Unauthorized payment");
        }

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return;
        }

        try {

            JSONObject attributes = new JSONObject();

            attributes.put(
                    "razorpay_order_id",
                    payment.getRazorpayOrderId()
            );

            attributes.put(
                    "razorpay_payment_id",
                    request.getRazorpayPaymentId()
            );

            attributes.put(
                    "razorpay_signature",
                    request.getRazorpaySignature()
            );

            boolean signatureValid =
                    Utils.verifyPaymentSignature(attributes, keySecret);

            if (!signatureValid) {
                throw new IllegalArgumentException(
                        "Invalid Razorpay payment signature"
                );
            }

            // Verify the actual payment status with Razorpay.
            com.razorpay.Payment razorpayPayment =
                    razorpayClient.payments.fetch(
                            request.getRazorpayPaymentId()
                    );

            if (!payment.getRazorpayOrderId().equals(
                    razorpayPayment.get("order_id"))) {
                throw new IllegalArgumentException(
                        "Payment order mismatch"
                );
            }

            if (!"captured".equals(
                    razorpayPayment.get("status"))) {
                throw new IllegalStateException(
                        "Payment has not been captured"
                );
            }

            long expectedAmount = payment.getAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .longValueExact();

            long actualAmount = ((Number)
                    razorpayPayment.get("amount")).longValue();

            if (expectedAmount != actualAmount ||
                    !"INR".equals(razorpayPayment.get("currency"))) {
                throw new IllegalArgumentException(
                        "Payment amount or currency mismatch"
                );
            }

            payment.setRazorpayPaymentId(
                    request.getRazorpayPaymentId()
            );

            payment.setStatus(PaymentStatus.SUCCESS);

            Payment saved = paymentRepository.save(payment);

            notifyEventService(saved);

        } catch (Exception e) {
            log.error("Payment verification failed", e);
            throw new IllegalStateException(
                    "Payment verification failed", e
            );
        }
    }
    @Override
    public void handleCapturedPayment(String razorpayPaymentId) {

        try {
            com.razorpay.Payment razorpayPayment =
                    razorpayClient.payments.fetch(razorpayPaymentId);

            if (!"captured".equals(razorpayPayment.get("status"))) {
                return;
            }

            String orderId = razorpayPayment.get("order_id");

            Payment payment = paymentRepository
                    .findByRazorpayOrderId(orderId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Payment order not found"));

            long expectedAmount = payment.getAmount()
                    .multiply(BigDecimal.valueOf(100))
                    .longValueExact();

            long actualAmount = ((Number)
                    razorpayPayment.get("amount")).longValue();

            if (expectedAmount != actualAmount ||
                    !"INR".equals(razorpayPayment.get("currency"))) {
                throw new IllegalStateException("Payment details mismatch");
            }

            if (payment.getStatus() != PaymentStatus.SUCCESS) {
                payment.setRazorpayPaymentId(razorpayPaymentId);
                payment.setStatus(PaymentStatus.SUCCESS);

                payment = paymentRepository.save(payment);
            }

            // Also retry booking confirmation if an earlier call failed.
            notifyEventService(payment);

        } catch (Exception e) {
            log.error("Captured payment processing failed", e);
            throw new IllegalStateException(
                    "Unable to process captured payment", e
            );
        }
    }

    private void notifyEventService(Payment payment) {

        EventBookingPaymentUpdate update =
                new EventBookingPaymentUpdate(
                        payment.getBookingId(),
                        payment.getUserId(),
                        payment.getId(),
                        payment.getRazorpayPaymentId()
                );

        eventServiceClient.confirmBooking(update);
    }

    private PaymentOrderResponse toResponse(Payment payment) {

        long amountInPaise = payment.getAmount()
                .multiply(BigDecimal.valueOf(100))
                .longValueExact();

        return PaymentOrderResponse.builder()
                .paymentId(payment.getId())
                .bookingId(payment.getBookingId())
                .razorpayOrderId(payment.getRazorpayOrderId())
                .razorpayKeyId(keyId)
                .amount(amountInPaise)
                .currency(payment.getCurrency())
                .status(payment.getStatus().name())
                .build();
    }
}