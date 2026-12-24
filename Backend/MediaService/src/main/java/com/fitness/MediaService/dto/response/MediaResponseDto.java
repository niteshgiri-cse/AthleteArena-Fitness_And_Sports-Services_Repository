package com.fitness.MediaService.dto.response;

import com.fitness.MediaService.model.type.MediaCategory;
import com.fitness.MediaService.model.type.MediaType;
import lombok.*;

import java.time.Instant;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaResponseDto {

    private String id;

    private String userId;

    private String title;

    private String description;

    private String secureUrl;

    private String thumbnailUrl;

    private String streamingUrl;

    private MediaType mediaType;

    private Set<MediaCategory> categories;

    private Set<String> tags;

    private Instant createdAt;

    private Instant updatedAt;
}
