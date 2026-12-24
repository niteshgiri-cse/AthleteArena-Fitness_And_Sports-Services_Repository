
package com.fitness.MediaService.impl;

import com.fitness.MediaService.dto.request.MediaRequestDto;
import com.fitness.MediaService.dto.response.FileResponseDto;
import com.fitness.MediaService.dto.response.MediaResponseDto;
import com.fitness.MediaService.model.MediaPost;
import com.fitness.MediaService.model.type.MediaCategory;
import com.fitness.MediaService.model.type.MediaType;
import com.fitness.MediaService.repository.MediaRepository;
import com.fitness.MediaService.service.CloudinaryMediaService;
import com.fitness.MediaService.service.MediaService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class MediaServiceImpl implements MediaService {

    private final MediaRepository mediaRepository;

    private final CloudinaryMediaService cloudinaryMediaService;

    // =========================
    // Upload Media
    // =========================

    @Override
    public MediaResponseDto uploadMedia(MediaRequestDto request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Media request cannot be null"
            );
        }

        String userId = getCurrentUserId();

        MultipartFile file = request.getFile();

        validateFile(file);

        MediaType mediaType = getMediaType(file);

        FileResponseDto uploadedFile = uploadFile(file, mediaType);

        MediaPost post = MediaPost.builder()
                .userId(userId)
                .title(request.getTitle())
                .description(request.getDescription())
                .publicId(uploadedFile.getPublicId())
                .url(uploadedFile.getUrl())
                .secureUrl(uploadedFile.getSecureUrl())
                .thumbnailUrl(uploadedFile.getThumbnailUrl())
                .streamingUrl(uploadedFile.getStreamingUrl())
                .mediaType(mediaType)
                .categories(resolveCategories(request.getCategories()))
                .tags(request.getTags() == null
                        ? new HashSet<>()
                        : new HashSet<>(request.getTags()))
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        MediaPost savedPost;

        try {

            savedPost = mediaRepository.save(post);

        } catch (RuntimeException exception) {

            cleanupCloudinaryFile(
                    uploadedFile.getPublicId(),
                    mediaType
            );

            throw exception;
        }

        return mapToDto(savedPost);
    }

    // =========================
    // Update Media
    // =========================

    @Override
    public MediaResponseDto updateMedia(
            String mediaId,
            MediaRequestDto request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Media request cannot be null"
            );
        }

        String userId = getCurrentUserId();

        MediaPost post = findMedia(mediaId);

        checkOwnership(post, userId);

        // Update title
        if (request.getTitle() != null) {
            post.setTitle(request.getTitle());
        }

        // Update description
        if (request.getDescription() != null) {
            post.setDescription(request.getDescription());
        }

        // Update categories
        if (request.getCategories() != null) {
            post.setCategories(
                    resolveCategories(request.getCategories())
            );
        }

        // Update tags
        if (request.getTags() != null) {
            post.setTags(new HashSet<>(request.getTags()));
        }

        FileResponseDto newFile = null;

        String oldPublicId = null;

        MediaType oldMediaType = null;

        MultipartFile file = request.getFile();

        // Replace existing file if new file is provided
        if (file != null && !file.isEmpty()) {

            validateFile(file);

            MediaType newMediaType = getMediaType(file);

            // Upload new file first
            newFile = uploadFile(file, newMediaType);

            oldPublicId = post.getPublicId();

            oldMediaType = post.getMediaType();

            post.setPublicId(newFile.getPublicId());
            post.setUrl(newFile.getUrl());
            post.setSecureUrl(newFile.getSecureUrl());
            post.setThumbnailUrl(newFile.getThumbnailUrl());
            post.setStreamingUrl(newFile.getStreamingUrl());
            post.setMediaType(newMediaType);
        }

        post.setUpdatedAt(Instant.now());

        MediaPost savedPost;

        try {

            savedPost = mediaRepository.save(post);

        } catch (RuntimeException exception) {

            // DB update failed.
            // Delete newly uploaded Cloudinary asset.

            if (newFile != null) {

                cleanupCloudinaryFile(
                        newFile.getPublicId(),
                        post.getMediaType()
                );
            }

            throw exception;
        }

        // DB update successful.
        // Now delete previous Cloudinary asset.

        if (newFile != null && oldPublicId != null) {

            cleanupCloudinaryFile(
                    oldPublicId,
                    oldMediaType
            );
        }

        return mapToDto(savedPost);
    }

    // =========================
    // Delete Media
    // =========================

    @Override
    public void deleteMedia(String mediaId) {

        String userId = getCurrentUserId();

        MediaPost post = findMedia(mediaId);

        checkOwnership(post, userId);

        String publicId = post.getPublicId();

        MediaType mediaType = post.getMediaType();

        // Delete MongoDB record first.
        mediaRepository.delete(post);

        // Then delete Cloudinary asset.
        // Failed cleanup must be retried separately.

        cleanupCloudinaryFile(
                publicId,
                mediaType
        );
    }

    // =========================
    // Get Media By ID
    // =========================

    @Override
    public MediaResponseDto getMediaById(String mediaId) {

        MediaPost post = findMedia(mediaId);

        return mapToDto(post);
    }

    // =========================
    // Get Feed
    // =========================

    @Override
    public Page<MediaResponseDto> getFeed(
            int page,
            int size) {

        validatePagination(page, size);

        Pageable pageable = createPageable(page, size);

        return mediaRepository.findAll(pageable)
                .map(this::mapToDto);
    }

    // =========================
    // Get User Posts
    // =========================

    @Override
    public Page<MediaResponseDto> getUserPosts(
            String userId,
            int page,
            int size) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "User ID cannot be empty"
            );
        }

        validatePagination(page, size);

        Pageable pageable = createPageable(page, size);

        return mediaRepository.findByUserId(userId, pageable)
                .map(this::mapToDto);
    }

    // =========================
    // Find Media
    // =========================

    private MediaPost findMedia(String mediaId) {

        if (mediaId == null || mediaId.isBlank()) {
            throw new IllegalArgumentException(
                    "Media ID cannot be empty"
            );
        }

        return mediaRepository.findById(mediaId)
                .orElseThrow(() ->
                        new RuntimeException("Media not found")
                );
    }

    // =========================
    // Current User
    // =========================

    private String getCurrentUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || "anonymousUser".equals(authentication.getName())) {

            throw new RuntimeException(
                    "User is not authenticated"
            );
        }

        return authentication.getName();
    }

    // =========================
    // Ownership Validation
    // =========================

    private void checkOwnership(
            MediaPost post,
            String userId) {

        if (!Objects.equals(post.getUserId(), userId)) {

            throw new RuntimeException(
                    "You cannot modify this media"
            );
        }
    }

    // =========================
    // Upload File
    // =========================

    private FileResponseDto uploadFile(
            MultipartFile file,
            MediaType mediaType) {

        if (mediaType == MediaType.IMAGE) {

            return cloudinaryMediaService.uploadImage(file);
        }

        return cloudinaryMediaService.uploadVideo(file);
    }

    // =========================
    // Delete Cloudinary File
    // =========================

    private void deleteCloudinaryFile(
            String publicId,
            MediaType mediaType) {

        if (publicId == null || publicId.isBlank()) {
            return;
        }

        String resourceType =
                mediaType == MediaType.VIDEO
                        ? "video"
                        : "image";

        cloudinaryMediaService.deleteMedia(
                publicId,
                resourceType
        );
    }

    // =========================
    // Safe Cloudinary Cleanup
    // =========================

    private void cleanupCloudinaryFile(
            String publicId,
            MediaType mediaType) {

        if (publicId == null || publicId.isBlank()) {
            return;
        }

        try {

            deleteCloudinaryFile(publicId, mediaType);

        } catch (RuntimeException exception) {

            log.error(
                    "Cloudinary cleanup failed. Public ID: {}",
                    publicId,
                    exception
            );

            // Production: persist this failed cleanup
            // in a cleanup/outbox collection for retry.
        }
    }

    // =========================
    // Get Media Type
    // =========================

    private MediaType getMediaType(MultipartFile file) {

        String contentType = file.getContentType();

        if (contentType != null
                && contentType.startsWith("image/")) {

            return MediaType.IMAGE;
        }

        if (contentType != null
                && contentType.startsWith("video/")) {

            return MediaType.VIDEO;
        }

        throw new IllegalArgumentException(
                "Only image and video files are supported"
        );
    }

    // =========================
    // File Validation
    // =========================

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "File is required"
            );
        }

        getMediaType(file);
    }

    // =========================
    // Resolve Categories
    // =========================

    private Set<MediaCategory> resolveCategories(
            Set<MediaCategory> categories) {

        Set<MediaCategory> result =
                categories == null
                        ? new HashSet<>()
                        : new HashSet<>(categories);

        if (result.isEmpty()) {
            result.add(MediaCategory.SPORTS);
        }

        return result;
    }

    // =========================
    // Pagination Validation
    // =========================

    private void validatePagination(
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 50) {

            throw new IllegalArgumentException(
                    "Invalid pagination values. "
                            + "Page must be >= 0 and "
                            + "size must be between 1 and 50"
            );
        }
    }

    // =========================
    // Create Pageable
    // =========================

    private Pageable createPageable(
            int page,
            int size) {

        return PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt"
                )
        );
    }

    // =========================
    // Entity To DTO
    // =========================

    private MediaResponseDto mapToDto(MediaPost post) {

        return MediaResponseDto.builder()
                .id(post.getId())
                .userId(post.getUserId())
                .title(post.getTitle())
                .description(post.getDescription())
                .secureUrl(post.getSecureUrl())
                .thumbnailUrl(post.getThumbnailUrl())
                .streamingUrl(post.getStreamingUrl())
                .mediaType(post.getMediaType())
                .categories(post.getCategories())
                .tags(post.getTags())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
    @Override
    public boolean isMediaOwnedByUser(
            String mediaId,
            String userId) {

        if (mediaId == null || mediaId.isBlank()
                || userId == null || userId.isBlank()) {
            return false;
        }

        return mediaRepository.findById(mediaId)
                .map(media -> userId.equals(media.getUserId()))
                .orElse(false);
    }
}
