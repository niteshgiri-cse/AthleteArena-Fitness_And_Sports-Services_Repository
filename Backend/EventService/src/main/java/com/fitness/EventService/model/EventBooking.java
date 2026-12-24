package com.fitness.EventService.model;


import com.fitness.EventService.model.type.BookingStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "event_bookings")
@CompoundIndex(
        name = "unique_event_user_booking",
        def = "{'eventId': 1, 'userId': 1}",
        unique = true
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventBooking {

    @Id
    private String id;

    private String eventId;

    private String userId;

    private BookingStatus status;
    private String paymentId;
    private String razorpayPaymentId;
    private BigDecimal amount;

    @CreatedDate
    private Instant createdAt;
}
