package com.fitness.EventService.dto.request;

import jakarta.validation.constraints.*;

import lombok.*;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventRequestDto {

    @NotBlank(message = "Event title is required")
    @Size(max = 150)
    private String title;

    @Size(max = 2000)
    private String description;

    @NotNull(message = "Event date is required")
    @Future(message = "Event date must be in future")
    private Instant dateAndTime;

    @NotBlank(message = "Location is required")
    @Size(max = 250)
    private String location;

    @NotNull
    @Positive(message = "Capacity must be greater than zero")
    private Long capacity;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal registrationFees;

    private MultipartFile image;
}