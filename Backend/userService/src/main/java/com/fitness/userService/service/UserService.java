
package com.fitness.userService.service;

import com.fitness.userService.dto.request.CreateUserProfileRequest;
import com.fitness.userService.dto.request.UserProfileRequestDto;
import com.fitness.userService.dto.response.UserProfileResponseDto;

public interface UserService {

    // Get logged-in user's profile
    UserProfileResponseDto getUserProfile();

    // Update logged-in user's profile
    UserProfileResponseDto updateUserProfile(
            UserProfileRequestDto request
    );

    // Create profile after user registration
    UserProfileResponseDto createProfile(
            CreateUserProfileRequest request
    );

    // Get another user's public profile
    UserProfileResponseDto getUserProfileById(
            String userId
    );

     boolean existByUserId(String userId);
}
