package com.fitness.EventService.service;

import com.fitness.EventService.dto.response.BookingResponseDto;

import java.util.List;

public interface EventBookingService {

    BookingResponseDto bookEvent(String eventId, String userId);

    List<BookingResponseDto> getMyBookings(String userId);

    void cancelBooking(String bookingId, String userId);
}