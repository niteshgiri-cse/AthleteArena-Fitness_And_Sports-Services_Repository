package com.fitness.paymentservice.config;


import com.fitness.paymentservice.dto.request.EventBookingPaymentUpdate;
import com.fitness.paymentservice.dto.response.EventBookingDetails;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class EventServiceClient {

    private final RestClient.Builder restClientBuilder;

    @Value("${event-service.url}")
    private String eventServiceUrl;

    @Value("${event-service.internal-secret}")
    private String internalSecret;

    private RestClient client() {
        return restClientBuilder
                .baseUrl(eventServiceUrl)
                .defaultHeader("X-Internal-Secret", internalSecret)
                .build();
    }

    public EventBookingDetails getBooking(String bookingId) {

        return client().get()
                .uri("/internal/bookings/{bookingId}", bookingId)
                .retrieve()
                .body(EventBookingDetails.class);
    }

    public void confirmBooking(EventBookingPaymentUpdate request) {

        client().post()
                .uri("/internal/bookings/confirm-payment")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}
