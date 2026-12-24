package com.fitness.EventService.controller;

import com.fitness.EventService.dto.response.BookingResponseDto;
import com.fitness.EventService.service.EventBookingService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventBookingController {

    private final EventBookingService bookingService;

    @PostMapping("/{eventId}/book")
    public ResponseEntity<BookingResponseDto> bookEvent(
            @PathVariable String eventId,
            JwtAuthenticationToken authentication) {

        String userId = authentication.getToken().getSubject();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(bookingService.bookEvent(eventId, userId));
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<List<BookingResponseDto>> getMyBookings(
            JwtAuthenticationToken authentication) {

        String userId = authentication.getToken().getSubject();

        return ResponseEntity.ok(
                bookingService.getMyBookings(userId)
        );
    }

    @DeleteMapping("/bookings/{bookingId}")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable String bookingId,
            JwtAuthenticationToken authentication) {

        String userId = authentication.getToken().getSubject();

        bookingService.cancelBooking(bookingId, userId);

        return ResponseEntity.noContent().build();
    }
}