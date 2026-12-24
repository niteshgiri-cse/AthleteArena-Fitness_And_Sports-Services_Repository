package com.fitness.SocialService.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Document(collection = "posts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Post {

    @Id
    private String id;

    @Indexed
    private String userId;

    private String content;

    private String mediaId;

    @Builder.Default
    private Set<String> tags = new HashSet<>();

    private Instant createdAt;

    private Instant updatedAt;
}
