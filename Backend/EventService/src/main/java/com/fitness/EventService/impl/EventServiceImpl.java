package com.fitness.EventService.impl;

import com.fitness.EventService.dto.request.EventRequestDto;
import com.fitness.EventService.dto.response.EventBookingDetails;
import com.fitness.EventService.dto.response.EventResponseDto;

import com.fitness.EventService.exception.EventNotFoundException;
import com.fitness.EventService.exception.InvalidEventStateException;

import com.fitness.EventService.mapper.EventMapper;

import com.fitness.EventService.model.Event;
import com.fitness.EventService.model.EventBooking;
import com.fitness.EventService.model.type.BookingStatus;
import com.fitness.EventService.model.type.EventStatus;
import com.fitness.EventService.repository.EventBookingRepository;
import com.fitness.EventService.repository.EventRepository;

import com.fitness.EventService.service.CloudinaryImageService;
import com.fitness.EventService.service.EventService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventServiceImpl implements EventService {

    private static final long MAX_IMAGE_SIZE =
            5L * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES =
            Set.of(
                    "image/jpeg",
                    "image/png",
                    "image/webp"
            );

    private final EventRepository eventRepository;
    private final EventBookingRepository eventBookingRepository;

    private final CloudinaryImageService cloudinaryImageService;

    private final EventMapper eventMapper;

    @Override
    public EventResponseDto createEvent(EventRequestDto request) {

        validateImage(request.getImage());

        CloudinaryImageService.ImageUploadResult uploaded =
                cloudinaryImageService.upload(request.getImage());

        try {

            Event event = Event.builder()
                    .title(request.getTitle().trim())
                    .description(request.getDescription())
                    .dateAndTime(request.getDateAndTime())
                    .location(request.getLocation().trim())
                    .status(EventStatus.DRAFT)
                    .capacity(request.getCapacity())
                    .registeredCount(0)
                    .registrationFees(request.getRegistrationFees())
                    .imageUrl(uploaded.imageUrl())
                    .imagePublicId(uploaded.publicId())
                    .build();

            return eventMapper.toResponse(
                    eventRepository.save(event));

        } catch (RuntimeException ex) {

            cleanupImage(uploaded.publicId());

            throw ex;
        }
    }

    @Override
    public EventResponseDto getEventById(String eventId) {

        return eventMapper.toResponse(
                findEvent(eventId));
    }

    @Override
    public Page<EventResponseDto> getAllEvents(
            EventStatus status,
            String keyword,
            Pageable pageable) {

        boolean hasKeyword =
                keyword != null && !keyword.isBlank();

        Page<Event> events;

        if (status != null && hasKeyword) {

            events = eventRepository
                    .findByStatusAndTitleContainingIgnoreCase(
                            status,
                            keyword.trim(),
                            pageable);

        } else if (status != null) {

            events = eventRepository.findByStatus(
                    status, pageable);

        } else if (hasKeyword) {

            events = eventRepository
                    .findByTitleContainingIgnoreCase(
                            keyword.trim(), pageable);

        } else {

            events = eventRepository.findAll(pageable);
        }

        return events.map(eventMapper::toResponse);
    }

    @Override
    public EventResponseDto updateEvent(
            String eventId,
            EventRequestDto request) {

        Event event = findEvent(eventId);

        if (request.getCapacity() < event.getRegisteredCount()) {

            throw new InvalidEventStateException(
                    "Capacity cannot be less than registered participants");
        }

        MultipartFile image = request.getImage();

        CloudinaryImageService.ImageUploadResult uploaded = null;

        if (image != null && !image.isEmpty()) {

            validateImage(image);

            uploaded = cloudinaryImageService.upload(image);
        }

        String oldPublicId = event.getImagePublicId();

        try {

            event.setTitle(request.getTitle().trim());
            event.setDescription(request.getDescription());
            event.setDateAndTime(request.getDateAndTime());
            event.setLocation(request.getLocation().trim());
            event.setCapacity(request.getCapacity());
            event.setRegistrationFees(request.getRegistrationFees());

            if (uploaded != null) {
                event.setImageUrl(uploaded.imageUrl());
                event.setImagePublicId(uploaded.publicId());
            }

            Event saved = eventRepository.save(event);

            if (uploaded != null) {
                cleanupImage(oldPublicId);
            }

            return eventMapper.toResponse(saved);

        } catch (RuntimeException ex) {

            if (uploaded != null) {
                cleanupImage(uploaded.publicId());
            }

            throw ex;
        }
    }

    @Override
    public EventResponseDto updateStatus(
            String eventId,
            EventStatus newStatus) {

        Event event = findEvent(eventId);

        EventStatus current = event.getStatus();

        boolean allowed = switch (current) {

            case DRAFT ->
                    newStatus == EventStatus.PUBLISHED
                            || newStatus == EventStatus.CANCELLED;

            case PUBLISHED ->
                    newStatus == EventStatus.CANCELLED
                            || newStatus == EventStatus.COMPLETED;

            case CANCELLED, COMPLETED -> false;
        };

        if (!allowed) {

            throw new InvalidEventStateException(
                    "Invalid status transition: "
                            + current + " -> " + newStatus);
        }

        event.setStatus(newStatus);

        return eventMapper.toResponse(
                eventRepository.save(event));
    }

    @Override
    public void deleteEvent(String eventId) {

        Event event = findEvent(eventId);

        if (event.getRegisteredCount() > 0) {

            throw new InvalidEventStateException(
                    "Cannot delete event with existing registrations");
        }

        eventRepository.delete(event);

        cleanupImage(event.getImagePublicId());
    }


    @Override
    public EventBookingDetails getBookingForPayment(String bookingId) {

        EventBooking booking = eventBookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking not found: " + bookingId
                        )
                );

        // Only pending bookings can proceed to payment
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new InvalidEventStateException(
                    "Booking is not eligible for payment. Current status: "
                            + booking.getStatus()
            );
        }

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
            String razorpayPaymentId
    ) {

        EventBooking booking = eventBookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking not found: " + bookingId
                        )
                );

        // Validate booking ownership
        if (!booking.getUserId().equals(userId)) {
            throw new InvalidEventStateException(
                    "Booking does not belong to this user"
            );
        }

        // Validate payment identifiers
        if (paymentId == null || paymentId.isBlank()
                || razorpayPaymentId == null || razorpayPaymentId.isBlank()) {

            throw new IllegalArgumentException(
                    "Payment IDs cannot be empty"
            );
        }

        // Idempotency: same successful callback should not update twice
        if (booking.getStatus() == BookingStatus.CONFIRMED) {

            if (paymentId.equals(booking.getPaymentId())
                    && razorpayPaymentId.equals(
                    booking.getRazorpayPaymentId())) {
                return;
            }

            throw new InvalidEventStateException(
                    "Booking is already confirmed with another payment"
            );
        }

        // Only pending payment bookings can be confirmed
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new InvalidEventStateException(
                    "Cannot confirm booking with status: "
                            + booking.getStatus()
            );
        }

        // Save payment details
        booking.setPaymentId(paymentId);
        booking.setRazorpayPaymentId(razorpayPaymentId);

        // Update booking status
        booking.setStatus(BookingStatus.CONFIRMED);

        eventBookingRepository.save(booking);

        log.info(
                "Booking confirmed successfully. BookingId: {}, PaymentId: {}",
                bookingId,
                paymentId
        );
    }


    private Event findEvent(String eventId) {

        return eventRepository.findById(eventId)
                .orElseThrow(() ->
                        new EventNotFoundException(
                                "Event not found: " + eventId));
    }

    private void validateImage(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "Event image is required");
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {

            throw new IllegalArgumentException(
                    "Maximum image size is 5 MB");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !ALLOWED_TYPES.contains(contentType.toLowerCase())) {

            throw new IllegalArgumentException(
                    "Only JPEG, PNG and WEBP images are allowed");
        }
    }

    private void cleanupImage(String publicId) {

        if (publicId == null || publicId.isBlank()) {
            return;
        }

        try {

            cloudinaryImageService.delete(publicId);

        } catch (Exception ex) {

            log.error(
                    "Cloudinary cleanup failed. Public ID: {}",
                    publicId,
                    ex);
        }
    }
}