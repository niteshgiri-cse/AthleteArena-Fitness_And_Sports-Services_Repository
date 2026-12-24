
package com.fitness.SocialService.impl;

import com.fitness.SocialService.client.MediaClient;
import com.fitness.SocialService.dto.request.CreatePostRequest;
import com.fitness.SocialService.dto.response.PostResponse;
import com.fitness.SocialService.dto.response.UpdatePostRequest;
import com.fitness.SocialService.exception.ForbiddenException;
import com.fitness.SocialService.model.Post;
import com.fitness.SocialService.repository.CommentRepository;
import com.fitness.SocialService.repository.LikeRepository;
import com.fitness.SocialService.repository.PostRepository;
import com.fitness.SocialService.service.PostService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;
    private final MediaClient mediaClient;
    private final ServiceSupport support;

    @Override
    public PostResponse create(CreatePostRequest request) {

        if ((request.content() == null ||
                request.content().isBlank()) &&
                (request.mediaId() == null ||
                        request.mediaId().isBlank())) {

            throw new IllegalArgumentException(
                    "Post must contain content or media"
            );
        }

        String mediaId = clean(request.mediaId());

        // Verify media ownership before creating the post.
        if (mediaId != null) {
            verifyMediaOwnership(mediaId);
        }

        Instant now = Instant.now();

        Post post = Post.builder()
                .userId(support.currentUserId())
                .content(clean(request.content()))
                .mediaId(mediaId)
                .tags(normalizeTags(request.tags()))
                .createdAt(now)
                .updatedAt(now)
                .build();

        return mapToResponse(
                postRepository.save(post)
        );
    }

    @Override
    public PostResponse update(
            String postId,
            UpdatePostRequest request) {

        Post post = support.findPost(postId);

        checkOwnership(post.getUserId());

        if (request.content() != null) {
            post.setContent(clean(request.content()));
        }

        if (request.mediaId() != null) {

            String newMediaId = clean(request.mediaId());

            // Verify only when attaching a different media.
            if (newMediaId != null &&
                    !newMediaId.equals(post.getMediaId())) {

                verifyMediaOwnership(newMediaId);
            }

            post.setMediaId(newMediaId);
        }

        if (request.tags() != null) {
            post.setTags(normalizeTags(request.tags()));
        }

        if ((post.getContent() == null ||
                post.getContent().isBlank()) &&
                (post.getMediaId() == null ||
                        post.getMediaId().isBlank())) {

            throw new IllegalArgumentException(
                    "Post must contain content or media"
            );
        }

        post.setUpdatedAt(Instant.now());

        return mapToResponse(
                postRepository.save(post)
        );
    }

    @Override
    public void delete(String postId) {

        Post post = support.findPost(postId);

        checkOwnership(post.getUserId());

        // Delete dependent Social Service records first.
        commentRepository.deleteByPostId(postId);

        likeRepository.deleteByPostId(postId);

        postRepository.delete(post);

        // Do not delete media from Media Service here.
        // Media may be referenced by other posts.
    }

    @Override
    public PostResponse getById(String postId) {

        return mapToResponse(
                support.findPost(postId)
        );
    }

    @Override
    public Page<PostResponse> feed(int page, int size) {

        return postRepository
                .findAll(support.pageable(page, size))
                .map(this::mapToResponse);
    }

    @Override
    public Page<PostResponse> userPosts(
            String userId,
            int page,
            int size) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "User ID is required"
            );
        }

        return postRepository
                .findByUserId(
                        userId,
                        support.pageable(page, size)
                )
                .map(this::mapToResponse);
    }

    private void verifyMediaOwnership(String mediaId) {

        boolean owned =
                mediaClient.checkMediaOwnership(mediaId);

        if (!owned) {
            throw new ForbiddenException(
                    "You cannot use another user's media"
            );
        }
    }

    private PostResponse mapToResponse(Post post) {

        return new PostResponse(
                post.getId(),
                post.getUserId(),
                post.getContent(),
                post.getMediaId(),
                post.getTags(),
                likeRepository.countByPostId(post.getId()),
                commentRepository.countByPostId(post.getId()),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }

    private void checkOwnership(String ownerId) {

        if (!ownerId.equals(support.currentUserId())) {

            throw new ForbiddenException(
                    "You cannot modify another user's post"
            );
        }
    }

    private String clean(String value) {

        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    private Set<String> normalizeTags(Set<String> tags) {

        if (tags == null) {
            return new HashSet<>();
        }

        Set<String> result = new HashSet<>();

        for (String tag : tags) {

            if (tag != null && !tag.isBlank()) {
                result.add(tag.trim().toLowerCase());
            }
        }

        return result;
    }
}
