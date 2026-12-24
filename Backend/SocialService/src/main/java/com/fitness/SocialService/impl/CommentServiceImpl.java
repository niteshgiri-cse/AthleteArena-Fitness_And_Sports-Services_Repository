package com.fitness.SocialService.impl;

import com.fitness.SocialService.dto.request.CreateCommentRequest;
import com.fitness.SocialService.dto.request.UpdateCommentRequest;
import com.fitness.SocialService.dto.response.CommentResponse;
import com.fitness.SocialService.exception.ForbiddenException;
import com.fitness.SocialService.exception.ResourceNotFoundException;
import com.fitness.SocialService.model.Comment;
import com.fitness.SocialService.repository.CommentRepository;
import com.fitness.SocialService.service.CommentService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;

    private final ServiceSupport support;

    @Override
    public CommentResponse create(
            String postId,
            CreateCommentRequest request) {

        support.findPost(postId);

        Instant now = Instant.now();

        Comment comment = Comment.builder()
                .postId(postId)
                .userId(support.currentUserId())
                .content(request.content().trim())
                .createdAt(now)
                .updatedAt(now)
                .build();

        return mapToResponse(
                commentRepository.save(comment)
        );
    }

    @Override
    public CommentResponse update(
            String commentId,
            UpdateCommentRequest request) {

        Comment comment = findComment(commentId);

        checkOwnership(comment.getUserId());

        comment.setContent(request.content().trim());

        comment.setUpdatedAt(Instant.now());

        return mapToResponse(
                commentRepository.save(comment)
        );
    }

    @Override
    public void delete(String commentId) {

        Comment comment = findComment(commentId);

        checkOwnership(comment.getUserId());

        commentRepository.delete(comment);
    }

    @Override
    public Page<CommentResponse> list(
            String postId,
            int page,
            int size) {

        support.findPost(postId);

        return commentRepository
                .findByPostId(
                        postId,
                        support.pageable(page, size)
                )
                .map(this::mapToResponse);
    }

    private Comment findComment(String commentId) {

        if (commentId == null || commentId.isBlank()) {
            throw new IllegalArgumentException(
                    "Comment ID is required"
            );
        }

        return commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Comment not found"
                        )
                );
    }

    private void checkOwnership(String ownerId) {

        if (!ownerId.equals(support.currentUserId())) {

            throw new ForbiddenException(
                    "You cannot modify another user's comment"
            );
        }
    }

    private CommentResponse mapToResponse(Comment comment) {

        return new CommentResponse(
                comment.getId(),
                comment.getPostId(),
                comment.getUserId(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }
}