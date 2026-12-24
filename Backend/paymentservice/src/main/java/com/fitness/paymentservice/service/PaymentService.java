package com.fitness.paymentservice.service;

import com.fitness.paymentservice.dto.request.CreatePaymentRequest;
import com.fitness.paymentservice.dto.request.VerifyPaymentRequest;
import com.fitness.paymentservice.dto.response.PaymentOrderResponse;

public interface PaymentService {

    PaymentOrderResponse createOrder(
            CreatePaymentRequest request,
            String userId
    );

    void verifyPayment(
            VerifyPaymentRequest request,
            String userId
    );

    void handleCapturedPayment(String razorpayPaymentId);
}