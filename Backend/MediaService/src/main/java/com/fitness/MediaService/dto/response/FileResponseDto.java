package com.fitness.MediaService.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileResponseDto {

    private String publicId;

    private String url;

    private String secureUrl;

    private String thumbnailUrl;

    private String streamingUrl;
}
