
package com.fitness.userService.impl;

import com.fitness.userService.dto.request.CreateUserProfileRequest;
import com.fitness.userService.dto.request.UserProfileRequestDto;
import com.fitness.userService.dto.response.UserProfileResponseDto;
import com.fitness.userService.exception.UserProfileAlreadyExistsException;
import com.fitness.userService.model.UserProfile;
import com.fitness.userService.repository.UserProfileRepository;
import com.fitness.userService.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserProfileRepository userProfileRepository;
    private final ModelMapper modelMapper;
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


    @Override
    @Transactional
    public UserProfileResponseDto createProfile(
            CreateUserProfileRequest request) {

        Objects.requireNonNull(
                request,
                "Request cannot be null"
        );

        // 1. Extract authenticated user ID
        String userId = getCurrentUserId();

        // 2. Validate request user ID
        if (!userId.equals(request.getUserId())) {
            throw new AccessDeniedException(
                    "User ID does not match authenticated user"
            );
        }

        // 3. Check existing profile
        if (userProfileRepository.existsByUserId(userId)) {
            throw new UserProfileAlreadyExistsException(
                    "User profile already exists"
            );
        }

        // 4. Build profile
        UserProfile profile = UserProfile.builder()
                .userId(userId)
                .firstName(request.getFirstName().trim())
                .lastName(
                        request.getLastName() == null
                                ? null
                                : request.getLastName().trim()
                )
                .tags(new HashSet<>())
                .createdAt(Instant.now())
                .build();

        // 5. Save profile
        UserProfile savedProfile =
                userProfileRepository.save(profile);

        log.info(
                "User profile created successfully. userId={}",
                userId
        );

        // 6. Return response
        return modelMapper.map(
                savedProfile,
                UserProfileResponseDto.class
        );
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
        return userProfileRepository.existsByUserId(userId);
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
