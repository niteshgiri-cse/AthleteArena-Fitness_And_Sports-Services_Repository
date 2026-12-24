package com.fitness.MediaService.controller;

import com.fitness.MediaService.dto.request.MediaRequestDto;
import com.fitness.MediaService.dto.response.MediaResponseDto;
import com.fitness.MediaService.service.MediaService;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/media")
@RequiredArgsConstructor
public class MediaController {

    private final MediaService mediaService;

    @PostMapping("/upload")
    public ResponseEntity<MediaResponseDto> uploadMedia(
            @ModelAttribute MediaRequestDto request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mediaService.uploadMedia(request));
    }

    @PutMapping("/{mediaId}")
    public ResponseEntity<MediaResponseDto> updateMedia(
            @PathVariable String mediaId,
            @ModelAttribute MediaRequestDto request) {

        return ResponseEntity.ok(
                mediaService.updateMedia(mediaId, request)
        );
    }

    @DeleteMapping("/{mediaId}")
    public ResponseEntity<Void> deleteMedia(
            @PathVariable String mediaId) {

        mediaService.deleteMedia(mediaId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{mediaId}")
    public ResponseEntity<MediaResponseDto> getMedia(
            @PathVariable String mediaId) {

        return ResponseEntity.ok(mediaService.getMediaById(mediaId));
    }

    @GetMapping("/feed")
    public ResponseEntity<Page<MediaResponseDto>> getFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(mediaService.getFeed(page, size));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<MediaResponseDto>> getUserPosts(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                mediaService.getUserPosts(userId, page, size)
        );
    }
}
