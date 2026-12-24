package com.fitness.SocialService.service;

import com.fitness.SocialService.dto.request.CreatePostRequest;
import com.fitness.SocialService.dto.response.PostResponse;
import com.fitness.SocialService.dto.response.UpdatePostRequest;
import org.springframework.data.domain.Page;

public interface PostService {

    PostResponse create(CreatePostRequest request);

    PostResponse update(
            String postId,
            UpdatePostRequest request
    );

    void delete(String postId);

    PostResponse getById(String postId);

    Page<PostResponse> feed(int page, int size);

    Page<PostResponse> userPosts(
            String userId,
            int page,
            int size
    );
}
