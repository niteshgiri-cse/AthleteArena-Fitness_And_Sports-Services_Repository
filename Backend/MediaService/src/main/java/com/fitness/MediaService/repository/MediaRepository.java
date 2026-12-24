package com.fitness.MediaService.repository;

import com.fitness.MediaService.model.MediaPost;
import com.fitness.MediaService.model.type.MediaCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MediaRepository
        extends MongoRepository<MediaPost, String> {
    Page<MediaPost> findByUserId(
            String userId,
            Pageable pageable
    );

    Page<MediaPost> findAllByOrderByCreatedAtDesc(
            Pageable pageable
    );

    Page<MediaPost> findByUserIdOrderByCreatedAtDesc(
            String userId,
            Pageable pageable
    );

    Page<MediaPost> findByCategoriesContainingOrderByCreatedAtDesc(
            MediaCategory category,
            Pageable pageable
    );

    Page<MediaPost> findByUserIdAndCategoriesContainingOrderByCreatedAtDesc(
            String userId,
            MediaCategory category,
            Pageable pageable
    );
}
