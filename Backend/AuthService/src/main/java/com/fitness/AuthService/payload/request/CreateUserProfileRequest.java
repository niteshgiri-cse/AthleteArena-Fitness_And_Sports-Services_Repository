package com.fitness.AuthService.payload.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserProfileRequest {

    @NotBlank(message = "User ID is required")
    private String userId;

    private String firstName;

    private String lastName;
}
