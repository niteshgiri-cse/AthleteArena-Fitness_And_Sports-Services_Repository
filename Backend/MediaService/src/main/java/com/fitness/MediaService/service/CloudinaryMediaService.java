package com.fitness.MediaService.service;

import com.fitness.MediaService.dto.response.FileResponseDto;
import org.springframework.web.multipart.MultipartFile;

public interface CloudinaryMediaService {

    FileResponseDto uploadImage(MultipartFile file);

    FileResponseDto uploadVideo(MultipartFile file);

    void deleteMedia(String publicId, String resourceType);
}