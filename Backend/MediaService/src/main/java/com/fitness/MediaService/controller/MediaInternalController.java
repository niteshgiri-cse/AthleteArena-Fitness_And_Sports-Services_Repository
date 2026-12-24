package com.fitness.MediaService.controller;


import com.fitness.MediaService.service.MediaService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/media")
@RequiredArgsConstructor
public class MediaInternalController {

    private final MediaService mediaService;

    @GetMapping("/{mediaId}/ownership")
    public ResponseEntity<MediaOwnershipResponse> checkOwnership(
            @PathVariable String mediaId,
            Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        boolean owned = mediaService.isMediaOwnedByUser(
                mediaId,
                authentication.getName()
        );

        return ResponseEntity.ok(
                new MediaOwnershipResponse(owned)
        );
    }

    public record MediaOwnershipResponse(boolean owned) {
    }
}

