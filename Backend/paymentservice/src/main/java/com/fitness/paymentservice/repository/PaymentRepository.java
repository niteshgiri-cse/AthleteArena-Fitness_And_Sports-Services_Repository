package com.fitness.paymentservice.repository;

import com.fitness.paymentservice.model.Payment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PaymentRepository
        extends MongoRepository<Payment, String> {

    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);

    Optional<Payment> findByBookingId(String bookingId);

    Optional<Payment> findByRazorpayPaymentId(String paymentId);
}