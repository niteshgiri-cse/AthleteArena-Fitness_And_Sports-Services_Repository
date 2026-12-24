package com.fitness.EventService.model;

import com.fitness.EventService.model.type.EventStatus;

import lombok.*;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Event {

    @Id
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

    private String imagePublicId;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Version
    private Long version;
}