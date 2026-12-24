package com.fitness.paymentservice.dto.response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrderResponse {

    private String paymentId;

    private String bookingId;

    private String razorpayOrderId;

    private String razorpayKeyId;

    private long amount;

    private String currency;

    private String status;
}