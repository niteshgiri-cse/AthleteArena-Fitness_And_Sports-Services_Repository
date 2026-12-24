package com.fitness.MediaService.model;

import com.fitness.MediaService.model.type.MediaCategory;
import com.fitness.MediaService.model.type.MediaType;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Document(collection = "media_posts")
@CompoundIndex(
        name = "feed_created_index",
        def = "{'createdAt': -1, '_id': -1}"
)
@CompoundIndex(
        name = "user_posts_index",
        def = "{'userId': 1, 'createdAt': -1}"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaPost {

    @Id
    private String id;

    @Indexed
    private String userId;

    private String title;

    private String description;

    private String publicId;

    private String url;

    private String secureUrl;

    private String thumbnailUrl;

    private String streamingUrl;

    private Long fileSize;

    private MediaType mediaType;

    @Builder.Default
    private Set<MediaCategory> categories = new HashSet<>();

    @Builder.Default
    private Set<String> tags = new HashSet<>();

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @Version
    private Long version;
}
