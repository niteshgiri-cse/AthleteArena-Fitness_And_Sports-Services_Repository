package com.fitness.EventService.repository;

import com.fitness.EventService.model.Event;
import com.fitness.EventService.model.type.EventStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface EventRepository
        extends MongoRepository<Event, String> {

    Page<Event> findByStatus(
            EventStatus status,
            Pageable pageable
    );

    Page<Event> findByTitleContainingIgnoreCase(
            String title,
            Pageable pageable
    );

    Page<Event> findByStatusAndTitleContainingIgnoreCase(
            EventStatus status,
            String title,
            Pageable pageable
    );
}