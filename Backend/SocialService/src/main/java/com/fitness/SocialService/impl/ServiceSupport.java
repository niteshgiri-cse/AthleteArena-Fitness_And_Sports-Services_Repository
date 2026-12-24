package com.fitness.SocialService.impl;

import com.fitness.SocialService.exception.ResourceNotFoundException;
import com.fitness.SocialService.model.Post;
import com.fitness.SocialService.repository.PostRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ServiceSupport {

    private final PostRepository postRepository;

    public String currentUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getPrincipal() == null) {

            throw new IllegalStateException(
                    "Authenticated user not found"
            );
        }

        return authentication.getPrincipal().toString();
    }

    public Post findPost(String postId) {

        if (postId == null || postId.isBlank()) {
            throw new IllegalArgumentException(
                    "Post ID is required"
            );
        }

        return postRepository.findById(postId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Post not found"
                        )
                );
    }

    public void validatePage(int page, int size) {

        if (page < 0 || size < 1 || size > 50) {

            throw new IllegalArgumentException(
                    "Page must be >= 0 and size must be between 1 and 50"
            );
        }
    }

    public PageRequest pageable(int page, int size) {

        validatePage(page, size);

        return PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt"
                )
        );
    }
}