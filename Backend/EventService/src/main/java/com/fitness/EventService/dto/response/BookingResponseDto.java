package com.fitness.EventService.dto.response;

import com.fitness.EventService.model.type.BookingStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponseDto {

    private String bookingId;
    private String eventId;
    private BookingStatus status;
    private BigDecimal amount;
    private Instant createdAt;
}