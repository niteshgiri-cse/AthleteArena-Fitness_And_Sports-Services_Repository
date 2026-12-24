package com.fitness.SocialService.controller;

import com.fitness.SocialService.dto.request.CreatePostRequest;
import com.fitness.SocialService.dto.response.PostResponse;
import com.fitness.SocialService.dto.response.UpdatePostRequest;
import com.fitness.SocialService.service.PostService;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse create(
            @Valid @RequestBody CreatePostRequest request) {

        return postService.create(request);
    }

    @PutMapping("/{postId}")
    public PostResponse update(
            @PathVariable String postId,
            @Valid @RequestBody UpdatePostRequest request) {

        return postService.update(postId, request);
    }

    @DeleteMapping("/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String postId) {

        postService.delete(postId);
    }

    @GetMapping("/{postId}")
    public PostResponse get(@PathVariable String postId) {

        return postService.getById(postId);
    }

    @GetMapping("/feed")
    public Page<PostResponse> feed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return postService.feed(page, size);
    }

    @GetMapping("/user/{userId}")
    public Page<PostResponse> userPosts(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return postService.userPosts(userId, page, size);
    }
}
