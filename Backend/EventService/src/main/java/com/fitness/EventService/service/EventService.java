package com.fitness.EventService.service;

import com.fitness.EventService.dto.request.EventRequestDto;
import com.fitness.EventService.dto.response.EventResponseDto;
import com.fitness.EventService.model.type.EventStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EventService {

    EventResponseDto createEvent(EventRequestDto request);

    EventResponseDto getEventById(String eventId);

    Page<EventResponseDto> getAllEvents(
            EventStatus status,
            String keyword,
            Pageable pageable
    );

    EventResponseDto updateEvent(
            String eventId,
            EventRequestDto request
    );

    EventResponseDto updateStatus(
            String eventId,
            EventStatus status
    );

    void deleteEvent(String eventId);
}