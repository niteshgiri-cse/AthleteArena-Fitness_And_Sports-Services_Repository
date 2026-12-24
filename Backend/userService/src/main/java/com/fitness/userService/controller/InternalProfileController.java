package com.fitness.userService.controller;

import com.fitness.userService.dto.request.CreateUserProfileRequest;
import com.fitness.userService.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/profiles")
@RequiredArgsConstructor
public class InternalProfileController {

    private final UserService userService;

    @Value("${internal.api.key}")
    private String internalApiKey;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createProfile(
            @RequestHeader("X-Internal-API-Key") String apiKey,
            @Valid @RequestBody CreateUserProfileRequest request
    ) {
        if (!internalApiKey.equals(apiKey)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid internal API key"
            );
        }

        userService.createProfile(request);
    }
}

