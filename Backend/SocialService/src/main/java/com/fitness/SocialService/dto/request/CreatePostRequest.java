package com.fitness.SocialService.dto.request;

import jakarta.validation.constraints.Size;

import java.util.Set;

public record CreatePostRequest(

        @Size(max = 3000)
        String content,

        @Size(max = 100)
        String mediaId,

        Set<@Size(max = 40) String> tags

) {}