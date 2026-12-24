package com.fitness.EventService.controller;

import com.fitness.EventService.dto.request.EventRequestDto;
import com.fitness.EventService.dto.request.EventStatusRequestDto;

import com.fitness.EventService.dto.response.ApiResponse;
import com.fitness.EventService.dto.response.EventResponseDto;

import com.fitness.EventService.model.type.EventStatus;

import com.fitness.EventService.service.EventService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
@Validated
public class EventController {

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of(
                    "createdAt",
                    "dateAndTime",
                    "title",
                    "registrationFees"
            );

    private final EventService eventService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<EventResponseDto>> createEvent(
            @Valid @ModelAttribute EventRequestDto request) {

        EventResponseDto response =
                eventService.createEvent(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Event created successfully",
                        response));
    }

    @GetMapping("/public")
    public ResponseEntity<ApiResponse<Page<EventResponseDto>>>
    getPublicEvents(

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Published events fetched successfully",
                        eventService.getAllEvents(
                                EventStatus.PUBLISHED,
                                null,
                                pageable
                        )
                )
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<EventResponseDto>>>
    getAllEvents(

            @RequestParam(required = false)
            EventStatus status,

            @RequestParam(required = false)
            String keyword,

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "DESC")
            Sort.Direction direction) {

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {

            throw new IllegalArgumentException(
                    "Invalid sorting field");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy)
        );

        Page<EventResponseDto> events =
                eventService.getAllEvents(
                        status,
                        keyword,
                        pageable
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Events fetched successfully",
                        events));
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventResponseDto>>
    getEventById(@PathVariable String eventId) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Event fetched successfully",
                        eventService.getEventById(eventId)));
    }

    @PutMapping(
            value = "/{eventId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ApiResponse<EventResponseDto>>
    updateEvent(
            @PathVariable String eventId,
            @Valid @ModelAttribute EventRequestDto request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Event updated successfully",
                        eventService.updateEvent(
                                eventId, request)));
    }

    @PatchMapping("/{eventId}/status")
    public ResponseEntity<ApiResponse<EventResponseDto>>
    updateStatus(
            @PathVariable String eventId,
            @Valid @RequestBody EventStatusRequestDto request) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Event status updated successfully",
                        eventService.updateStatus(
                                eventId,
                                request.getStatus())));
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<ApiResponse<Void>>
    deleteEvent(@PathVariable String eventId) {

        eventService.deleteEvent(eventId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Event deleted successfully",
                        null));
    }
}