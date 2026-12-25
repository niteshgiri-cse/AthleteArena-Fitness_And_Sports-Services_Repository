
package com.fitness.AuthService.payload.response;

import lombok.*;

import java.time.Instant;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponseDto {

    private String userId;

    private String firstName;

    private String lastName;

    private String bio;

    private String profileImageUrl;

    private String backgroundImageUrl;

    private Set<String> tags;

    private Instant createdAt;

    private Instant updatedAt;
}
