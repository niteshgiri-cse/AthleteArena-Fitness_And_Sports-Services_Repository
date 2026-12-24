package com.fitness.paymentservice.dto.request;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventBookingPaymentUpdate {

    private String bookingId;
    private String userId;
    private String paymentId;
    private String razorpayPaymentId;
}