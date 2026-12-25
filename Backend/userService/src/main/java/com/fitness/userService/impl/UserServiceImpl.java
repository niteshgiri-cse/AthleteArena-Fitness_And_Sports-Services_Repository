
package com.fitness.userService.impl;

import com.fitness.userService.dto.request.CreateUserProfileRequest;
import com.fitness.userService.dto.request.UserProfileRequestDto;
import com.fitness.userService.dto.response.UserProfileResponseDto;
import com.fitness.userService.model.UserProfile;
import com.fitness.userService.repository.UserProfileRepository;
import com.fitness.userService.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserProfileRepository userProfileRepository;

    // Get authenticated user ID from JWT
    private String getCurrentUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getName() == null ||
                "anonymousUser".equals(authentication.getName())) {

            throw new AccessDeniedException(
                    "User is not authenticated"
            );
        }

        return authentication.getName();
    }

    // 1. Get logged-in user's profile
    @Override
    public UserProfileResponseDto getUserProfile() {

        String userId = getCurrentUserId();

        UserProfile profile = getProfileOrThrow(userId);

        return mapToDto(profile);
    }

    // 2. Update logged-in user's profile
    @Override
    public UserProfileResponseDto updateUserProfile(
            UserProfileRequestDto request) {

        Objects.requireNonNull(request, "Request cannot be null");

        String userId = getCurrentUserId();

        UserProfile profile = getProfileOrThrow(userId);

        if (request.getFirstName() != null) {
            profile.setFirstName(request.getFirstName().trim());
        }

        if (request.getLastName() != null) {
            profile.setLastName(request.getLastName().trim());
        }

        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }

        if (request.getProfileImageUrl() != null) {
            profile.setProfileImageUrl(
                    request.getProfileImageUrl()
            );
        }

        if (request.getBackgroundImageUrl() != null) {
            profile.setBackgroundImageUrl(
                    request.getBackgroundImageUrl()
            );
        }

        if (request.getTags() != null) {
            profile.setTags(new HashSet<>(request.getTags()));
        }

        UserProfile updated =
                userProfileRepository.save(profile);

        return mapToDto(updated);
    }

    // 3. Create profile after registration
    // Only trusted AuthService should call this operation.
    @Override
    public void createProfile(CreateUserProfileRequest request) {

        Objects.requireNonNull(request, "Request cannot be null");

        if (!StringUtils.hasText(request.getUserId())) {
            throw new IllegalArgumentException(
                    "User ID is required"
            );
        }

        // Prevent duplicate profiles
        if (userProfileRepository.existsByUserId(
                request.getUserId())) {
            return;
        }

        UserProfile profile = UserProfile.builder()
                .userId(request.getUserId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .tags(new HashSet<>())
                .createdAt(Instant.now())
                .build();

        userProfileRepository.save(profile);
    }

    // 4. Get another user's public profile
    @Override
    public UserProfileResponseDto getUserProfileById(
            String userId) {

        if (!StringUtils.hasText(userId)) {
            throw new IllegalArgumentException(
                    "User ID is required"
            );
        }

        UserProfile profile = getProfileOrThrow(userId);

        return mapToDto(profile);
    }

    @Override
    public boolean existByUserId(String userId) {
        return userProfileRepository.existsById(userId);
    }

    // Find profile or throw exception
    private UserProfile getProfileOrThrow(String userId) {

        return userProfileRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User profile not found"
                        ));
    }

    // Entity to Response DTO
    private UserProfileResponseDto mapToDto(
            UserProfile profile) {

        return UserProfileResponseDto.builder()
                .userId(profile.getUserId())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .bio(profile.getBio())
                .profileImageUrl(profile.getProfileImageUrl())
                .backgroundImageUrl(
                        profile.getBackgroundImageUrl()
                )
                .tags(profile.getTags() == null
                        ? new HashSet<>()
                        : new HashSet<>(profile.getTags()))
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}
