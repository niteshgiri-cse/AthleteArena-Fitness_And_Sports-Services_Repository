package com.fitness.EventService.mapper;

import com.fitness.EventService.model.Event;

import com.fitness.EventService.dto.response.EventResponseDto;

import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public EventResponseDto toResponse(Event event) {

        return EventResponseDto.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .dateAndTime(event.getDateAndTime())
                .location(event.getLocation())
                .status(event.getStatus())
                .capacity(event.getCapacity())
                .registeredCount(event.getRegisteredCount())
                .registrationFees(event.getRegistrationFees())
                .imageUrl(event.getImageUrl())
                .createdAt(event.getCreatedAt())
                .updatedAt(event.getUpdatedAt())
                .build();
    }
}