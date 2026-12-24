
package com.fitness.MediaService.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;

import com.fitness.MediaService.dto.response.FileResponseDto;
import com.fitness.MediaService.service.CloudinaryMediaService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryMediaServiceImpl
        implements CloudinaryMediaService {

    private final Cloudinary cloudinary;

    private static final String FOLDER = "athlete-arena";

    private static final long MAX_IMAGE_SIZE =
            10L * 1024 * 1024;

    private static final long MAX_VIDEO_SIZE =
            100L * 1024 * 1024;

    // =========================
    // Upload Image
    // =========================

    @Override
    public FileResponseDto uploadImage(MultipartFile file) {

        validateFile(file, "image/", MAX_IMAGE_SIZE);

        try {

            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", "image",
                            "folder", FOLDER,
                            "unique_filename", true,
                            "overwrite", false
                    )
            );

            String publicId = result.get("public_id").toString();

            String url = result.get("url").toString();

            String secureUrl =
                    result.get("secure_url").toString();

            String thumbnailUrl = cloudinary.url()
                    .secure(true)
                    .transformation(
                            new Transformation()
                                    .width(400)
                                    .height(400)
                                    .crop("fill")
                                    .quality("auto")
                                    .fetchFormat("auto")
                    )
                    .generate(publicId);

            return FileResponseDto.builder()
                    .publicId(publicId)
                    .url(url)
                    .secureUrl(secureUrl)
                    .thumbnailUrl(thumbnailUrl)
                    .streamingUrl(null)
                    .build();

        } catch (IOException exception) {

            throw new RuntimeException(
                    "Image upload failed",
                    exception
            );
        }
    }

    // =========================
    // Upload Video
    // =========================

    @Override
    public FileResponseDto uploadVideo(MultipartFile file) {

        validateFile(file, "video/", MAX_VIDEO_SIZE);

        try {

            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", "video",
                            "folder", FOLDER,
                            "unique_filename", true,
                            "overwrite", false
                    )
            );

            String publicId = result.get("public_id").toString();

            String url = result.get("url").toString();

            String secureUrl =
                    result.get("secure_url").toString();

            String thumbnailUrl = cloudinary.url()
                    .secure(true)
                    .resourceType("video")
                    .format("jpg")
                    .generate(publicId);

            String streamingUrl = cloudinary.url()
                    .secure(true)
                    .resourceType("video")
                    .format("m3u8")
                    .generate(publicId);

            return FileResponseDto.builder()
                    .publicId(publicId)
                    .url(url)
                    .secureUrl(secureUrl)
                    .thumbnailUrl(thumbnailUrl)
                    .streamingUrl(streamingUrl)
                    .build();

        } catch (IOException exception) {

            throw new RuntimeException(
                    "Video upload failed",
                    exception
            );
        }
    }

    // =========================
    // Delete Media
    // =========================

    @Override
    public void deleteMedia(
            String publicId,
            String resourceType) {

        if (publicId == null || publicId.isBlank()) {
            throw new IllegalArgumentException(
                    "Public ID cannot be empty"
            );
        }

        if (!"image".equals(resourceType)
                && !"video".equals(resourceType)) {

            throw new IllegalArgumentException(
                    "Invalid resource type"
            );
        }

        try {

            Map<?, ?> result = cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap(
                            "resource_type", resourceType,
                            "invalidate", true
                    )
            );

            Object status = result.get("result");

            if (!"ok".equals(status)
                    && !"not found".equals(status)) {

                throw new RuntimeException(
                        "Cloudinary deletion failed: " + result
                );
            }

            log.info(
                    "Cloudinary asset deleted: {}",
                    publicId
            );

        } catch (IOException exception) {

            throw new RuntimeException(
                    "Unable to delete media from Cloudinary",
                    exception
            );
        }
    }

    // =========================
    // File Validation
    // =========================

    private void validateFile(
            MultipartFile file,
            String expectedType,
            long maxSize) {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "File cannot be empty"
            );
        }

        String contentType = file.getContentType();

        if (contentType == null
                || !contentType.startsWith(expectedType)) {

            throw new IllegalArgumentException(
                    "Invalid file type. Expected: " + expectedType
            );
        }

        if (file.getSize() > maxSize) {

            throw new IllegalArgumentException(
                    "Maximum allowed file size is "
                            + (maxSize / (1024 * 1024))
                            + " MB"
            );
        }
    }
}
