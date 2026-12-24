package com.fitness.MediaService.dto.request;

import com.fitness.MediaService.model.type.MediaCategory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MediaRequestDto {

    private MultipartFile file;

    private String title;

    private String description;

    private Set<MediaCategory> categories;

    private Set<String> tags;
}