package com.fitness.EventService.dto.request;

import com.fitness.EventService.model.type.EventStatus;

import jakarta.validation.constraints.NotNull;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventStatusRequestDto {

    @NotNull(message = "Event status is required")
    private EventStatus status;
}