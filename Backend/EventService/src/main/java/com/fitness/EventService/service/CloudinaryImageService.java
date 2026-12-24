package com.fitness.EventService.service;

import org.springframework.web.multipart.MultipartFile;

public interface CloudinaryImageService {

    ImageUploadResult upload(MultipartFile file);

    void delete(String publicId);

    record ImageUploadResult(
            String imageUrl,
            String publicId
    ) {}
}