package com.fitness.SocialService.dto.response;

import java.time.Instant;
import java.util.Set;

public record PostResponse(

        String id,

        String userId,

        String content,

        String mediaId,

        Set<String> tags,

        long likeCount,

        long commentCount,

        Instant createdAt,

        Instant updatedAt

) {}
