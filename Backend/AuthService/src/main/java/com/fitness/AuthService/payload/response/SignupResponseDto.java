package com.fitness.AuthService.payload.response;


import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SignupResponseDto {
    private String id;
    private String firstName;
    private String lastName;
    private String jwt;
}
