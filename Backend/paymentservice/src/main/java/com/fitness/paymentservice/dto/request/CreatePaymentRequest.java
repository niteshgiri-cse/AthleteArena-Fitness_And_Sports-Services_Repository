package com.fitness.paymentservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePaymentRequest {

    @NotBlank
    private String bookingId;

    @NotBlank
    private String eventId;

    @NotBlank
    private String userId;

    @NotNull
    @PositiveOrZero
    private BigDecimal amount;

}
