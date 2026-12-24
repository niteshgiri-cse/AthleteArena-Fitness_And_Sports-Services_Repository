package com.fitness.SocialService.dto.response;


import java.time.Instant;

public record CommentResponse(

        String id,

        String postId,

        String userId,

        String content,

        Instant createdAt,

        Instant updatedAt

) {}
