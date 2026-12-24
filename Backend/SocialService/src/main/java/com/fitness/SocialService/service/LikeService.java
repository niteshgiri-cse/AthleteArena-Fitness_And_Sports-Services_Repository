package com.fitness.SocialService.service;

public interface LikeService {

    void like(String postId);

    void unlike(String postId);

    long count(String postId);

    boolean isLikedByMe(String postId);
}