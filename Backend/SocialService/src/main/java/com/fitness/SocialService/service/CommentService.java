package com.fitness.SocialService.service;

import com.fitness.SocialService.dto.request.CreateCommentRequest;
import com.fitness.SocialService.dto.request.UpdateCommentRequest;
import com.fitness.SocialService.dto.response.CommentResponse;
import org.springframework.data.domain.Page;

public interface CommentService {

    CommentResponse create(
            String postId,
            CreateCommentRequest request
    );

    CommentResponse update(
            String commentId,
            UpdateCommentRequest request
    );

    void delete(String commentId);

    Page<CommentResponse> list(
            String postId,
            int page,
            int size
    );
}