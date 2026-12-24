package com.fitness.EventService.impl;

import com.fitness.EventService.dto.response.BookingResponseDto;
import com.fitness.EventService.dto.response.EventBookingDetails;
import com.fitness.EventService.model.Event;
import com.fitness.EventService.model.EventBooking;
import com.fitness.EventService.model.type.BookingStatus;
import com.fitness.EventService.repository.EventBookingRepository;
import com.fitness.EventService.repository.EventRepository;
import com.fitness.EventService.service.EventBookingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventBookingServiceImpl implements EventBookingService {

    private final EventRepository eventRepository;
    private final EventBookingRepository bookingRepository;
    private final MongoTemplate mongoTemplate;

    @Override
    public BookingResponseDto bookEvent(String eventId, String userId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found"));

        if (!"PUBLISHED".equalsIgnoreCase(String.valueOf(event.getStatus()))) {
            throw new IllegalStateException("Event is not available for booking");
        }

        if (bookingRepository.existsByEventIdAndUserId(eventId, userId)) {
            throw new IllegalStateException("You have already booked this event");
        }

        // Atomically reserve one seat.
        Query seatQuery = Query.query(
                Criteria.where("_id").is(eventId)
                        .and("status").is("PUBLISHED")
                        .and("registeredCount").lt(event.getCapacity())
        );

        Update seatUpdate = new Update()
                .inc("registeredCount", 1);

        var seatResult = mongoTemplate.updateFirst(
                seatQuery,
                seatUpdate,
                Event.class
        );

        if (seatResult.getModifiedCount() == 0) {
            throw new IllegalStateException("No seats available");
        }

        // Free events are confirmed immediately.
        // Paid events remain pending until PaymentService verifies payment.
        boolean freeEvent = event.getRegistrationFees()
                .compareTo(BigDecimal.ZERO) <= 0;

        EventBooking booking = EventBooking.builder()
                .eventId(eventId)
                .userId(userId)
                .amount(event.getRegistrationFees())
                .status(freeEvent
                        ? BookingStatus.CONFIRMED
                        : BookingStatus.PENDING_PAYMENT)
                .build();

        try {
            EventBooking saved = bookingRepository.save(booking);
            return mapToResponse(saved);

        } catch (DuplicateKeyException e) {

            // Undo reserved seat if duplicate booking wins the race.
            mongoTemplate.updateFirst(
                    Query.query(Criteria.where("_id").is(eventId)),
                    new Update().inc("registeredCount", -1),
                    Event.class
            );
            throw new IllegalStateException(
                    "You have already booked this event"
            );
        }
    }

    @Override
    public List<BookingResponseDto> getMyBookings(String userId) {

        return bookingRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public void cancelBooking(String bookingId, String userId) {

        EventBooking booking = bookingRepository
                .findByIdAndUserId(bookingId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        mongoTemplate.updateFirst(
                Query.query(
                        Criteria.where("_id").is(booking.getEventId())
                                .and("registeredCount").gt(0)
                ),
                new Update().inc("registeredCount", -1),
                Event.class
        );
    }

    private BookingResponseDto mapToResponse(EventBooking booking) {

        return BookingResponseDto.builder()
                .bookingId(booking.getId())
                .eventId(booking.getEventId())
                .status(booking.getStatus())
                .amount(booking.getAmount())
                .createdAt(booking.getCreatedAt())
                .build();
    }
    @Override
    public EventBookingDetails getBookingForPayment(String bookingId) {

        EventBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found"));

        return EventBookingDetails.builder()
                .bookingId(booking.getId())
                .eventId(booking.getEventId())
                .userId(booking.getUserId())
                .amount(booking.getAmount())
                .status(booking.getStatus().name())
                .build();
    }

    @Override
    public void confirmPayment(
            String bookingId,
            String userId,
            String paymentId,
            String razorpayPaymentId) {

        EventBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found"));

        if (!booking.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Booking user mismatch");
        }

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return;
        }

        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Booking is not pending payment");
        }

        booking.setPaymentId(paymentId);
        booking.setRazorpayPaymentId(razorpayPaymentId);
        booking.setStatus(BookingStatus.CONFIRMED);

        bookingRepository.save(booking);
    }
}