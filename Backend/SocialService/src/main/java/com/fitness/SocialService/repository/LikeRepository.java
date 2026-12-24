package com.fitness.SocialService.repository;

import com.fitness.SocialService.model.Like;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LikeRepository extends MongoRepository<Like, String> {

    boolean existsByUserIdAndPostId(String userId, String postId);

    long countByPostId(String postId);

    void deleteByUserIdAndPostId(String userId, String postId);

    void deleteByPostId(String postId);
}
