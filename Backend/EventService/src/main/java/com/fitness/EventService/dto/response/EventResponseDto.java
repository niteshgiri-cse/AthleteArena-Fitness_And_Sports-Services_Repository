package com.fitness.EventService.dto.response;

import com.fitness.EventService.model.type.EventStatus;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponseDto {

    private String id;

    private String title;

    private String description;

    private Instant dateAndTime;

    private String location;

    private EventStatus status;

    private long capacity;

    private long registeredCount;

    private BigDecimal registrationFees;

    private String imageUrl;

    private Instant createdAt;

    private Instant updatedAt;
}