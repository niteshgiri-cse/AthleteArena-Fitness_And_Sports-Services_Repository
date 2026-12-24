package com.fitness.userService.dto.request;


import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileRequestDto {

    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    @Size(max = 500)
    private String bio;

    private String profileImageUrl;

    private String backgroundImageUrl;

    private Set<String> tags;
}
