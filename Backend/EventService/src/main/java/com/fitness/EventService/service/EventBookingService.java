package com.fitness.EventService.service;

import com.fitness.EventService.dto.response.BookingResponseDto;
import com.fitness.EventService.dto.response.EventBookingDetails;

import java.util.List;

public interface EventBookingService {

    BookingResponseDto bookEvent(String eventId, String userId);

    List<BookingResponseDto> getMyBookings(String userId);

    void cancelBooking(String bookingId, String userId);

    EventBookingDetails getBookingForPayment(String bookingId);

    void confirmPayment(String bookingId, String userId, String paymentId, String razorpayPaymentId);
}