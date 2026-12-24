package com.fitness.EventService.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import com.fitness.EventService.service.CloudinaryImageService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryImageServiceImpl
        implements CloudinaryImageService {

    private static final String FOLDER =
            "athlete-arena/events";

    private final Cloudinary cloudinary;

    @Override
    public ImageUploadResult upload(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Event image is required");
        }

        try {

            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", FOLDER,
                            "resource_type", "image",
                            "unique_filename", true,
                            "overwrite", false
                    )
            );

            Object url = result.get("secure_url");
            Object id = result.get("public_id");

            if (url == null || id == null) {
                throw new IllegalStateException(
                        "Invalid Cloudinary response");
            }

            return new ImageUploadResult(
                    url.toString(),
                    id.toString()
            );

        } catch (IOException ex) {

            log.error("Cloudinary upload failed", ex);

            throw new IllegalStateException(
                    "Unable to upload event image");
        }
    }

    @Override
    public void delete(String publicId) {

        if (publicId == null || publicId.isBlank()) {
            return;
        }

        try {

            Map<?, ?> result = cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap(
                            "invalidate", true,
                            "resource_type", "image"
                    )
            );

            String status = String.valueOf(
                    result.get("result"));

            if (!"ok".equals(status)
                    && !"not found".equals(status)) {

                throw new IllegalStateException(
                        "Cloudinary deletion failed");
            }

        } catch (Exception ex) {

            log.error(
                    "Cloudinary deletion failed for {}",
                    publicId,
                    ex
            );

            throw new IllegalStateException(
                    "Unable to delete event image");
        }
    }
}