package com.fitness.SocialService.impl;

import com.fitness.SocialService.model.Like;
import com.fitness.SocialService.repository.LikeRepository;
import com.fitness.SocialService.service.LikeService;
import lombok.RequiredArgsConstructor;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private final LikeRepository likeRepository;

    private final ServiceSupport support;

    @Override
    public void like(String postId) {

        support.findPost(postId);

        String userId = support.currentUserId();

        if (likeRepository.existsByUserIdAndPostId(
                userId, postId)) {
            return;
        }

        try {

            Like like = Like.builder()
                    .userId(userId)
                    .postId(postId)
                    .createdAt(Instant.now())
                    .build();

            likeRepository.save(like);

        } catch (DuplicateKeyException exception) {

            // Concurrent duplicate like request.
            // Unique compound index prevents duplicate records.
        }
    }

    @Override
    public void unlike(String postId) {

        support.findPost(postId);

        likeRepository.deleteByUserIdAndPostId(
                support.currentUserId(),
                postId
        );
    }

    @Override
    public long count(String postId) {

        support.findPost(postId);

        return likeRepository.countByPostId(postId);
    }

    @Override
    public boolean isLikedByMe(String postId) {

        support.findPost(postId);

        return likeRepository.existsByUserIdAndPostId(
                support.currentUserId(),
                postId
        );
    }
}
