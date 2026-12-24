package com.fitness.EventService.repository;

import com.fitness.EventService.model.EventBooking;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface EventBookingRepository
        extends MongoRepository<EventBooking, String> {

    boolean existsByEventIdAndUserId(String eventId, String userId);

    Optional<EventBooking> findByIdAndUserId(
            String bookingId,
            String userId
    );

    List<EventBooking> findByUserIdOrderByCreatedAtDesc(String userId);
}