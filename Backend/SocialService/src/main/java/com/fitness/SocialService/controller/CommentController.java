package com.fitness.SocialService.controller;

import com.fitness.SocialService.dto.request.CreateCommentRequest;
import com.fitness.SocialService.dto.request.UpdateCommentRequest;
import com.fitness.SocialService.dto.response.CommentResponse;
import com.fitness.SocialService.service.CommentService;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/api/v1/posts/{postId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(
            @PathVariable String postId,
            @Valid @RequestBody CreateCommentRequest request) {

        return commentService.create(postId, request);
    }

    @GetMapping("/api/v1/posts/{postId}/comments")
    public Page<CommentResponse> list(
            @PathVariable String postId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return commentService.list(postId, page, size);
    }

    @PutMapping("/api/v1/comments/{commentId}")
    public CommentResponse update(
            @PathVariable String commentId,
            @Valid @RequestBody UpdateCommentRequest request) {

        return commentService.update(commentId, request);
    }

    @DeleteMapping("/api/v1/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String commentId) {

        commentService.delete(commentId);
    }
}