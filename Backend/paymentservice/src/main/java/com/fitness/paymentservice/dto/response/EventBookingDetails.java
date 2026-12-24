package com.fitness.paymentservice.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventBookingDetails {

    private String bookingId;
    private String eventId;
    private String userId;
    private BigDecimal amount;
    private String status;
}