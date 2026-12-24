package com.fitness.SocialService.controller;

import com.fitness.SocialService.service.LikeService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/posts/{postId}/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> like(
            @PathVariable String postId) {

        likeService.like(postId);

        return Map.of(
                "postId", postId,
                "liked", true
        );
    }

    @DeleteMapping
    public Map<String, Object> unlike(
            @PathVariable String postId) {

        likeService.unlike(postId);

        return Map.of(
                "postId", postId,
                "liked", false
        );
    }

    @GetMapping("/count")
    public Map<String, Object> count(
            @PathVariable String postId) {

        return Map.of(
                "postId", postId,
                "likeCount", likeService.count(postId)
        );
    }

    @GetMapping("/me")
    public Map<String, Object> myLikeStatus(
            @PathVariable String postId) {

        return Map.of(
                "postId", postId,
                "likedByMe", likeService.isLikedByMe(postId)
        );
    }
}