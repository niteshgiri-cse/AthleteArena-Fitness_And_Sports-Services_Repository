package com.fitness.SocialService.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCommentRequest(

        @NotBlank(message = "Comment cannot be empty")
        @Size(max = 1000)
        String content

) {}