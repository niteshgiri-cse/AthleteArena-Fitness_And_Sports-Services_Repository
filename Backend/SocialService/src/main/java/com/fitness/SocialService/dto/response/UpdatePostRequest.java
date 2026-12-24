package com.fitness.SocialService.dto.response;

import jakarta.validation.constraints.Size;

import java.util.Set;

public record UpdatePostRequest(

        @Size(max = 3000)
        String content,

        @Size(max = 100)
        String mediaId,

        Set<@Size(max = 40) String> tags

) {}