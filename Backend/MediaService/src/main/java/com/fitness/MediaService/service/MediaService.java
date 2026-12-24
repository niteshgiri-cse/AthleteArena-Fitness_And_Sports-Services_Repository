package com.fitness.MediaService.service;

import com.fitness.MediaService.dto.request.MediaRequestDto;
import com.fitness.MediaService.dto.response.MediaResponseDto;
import org.springframework.data.domain.Page;
public interface MediaService {

    MediaResponseDto uploadMedia(MediaRequestDto request);

    MediaResponseDto updateMedia(String mediaId, MediaRequestDto request);

    void deleteMedia(String mediaId);

    MediaResponseDto getMediaById(String mediaId);

    Page<MediaResponseDto> getFeed(int page, int size);

    Page<MediaResponseDto> getUserPosts(String userId, int page, int size);
    boolean isMediaOwnedByUser(String mediaId, String userId);
}