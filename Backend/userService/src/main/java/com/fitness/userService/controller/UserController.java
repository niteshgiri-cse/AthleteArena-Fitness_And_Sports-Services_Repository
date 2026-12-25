package com.fitness.userService.controller;

import com.fitness.userService.dto.request.CreateUserProfileRequest;
import com.fitness.userService.dto.request.UserProfileRequestDto;
import com.fitness.userService.dto.response.UserProfileResponseDto;
import com.fitness.userService.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Get logged-in user's profile
    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponseDto> getUserProfile() {

        return ResponseEntity.ok(
                userService.getUserProfile()
        );
    }

    // Update logged-in user's profile
    @PutMapping("/profile")
    public ResponseEntity<UserProfileResponseDto> updateUserProfile(
            @Valid @RequestBody UserProfileRequestDto request) {

        return ResponseEntity.ok(
                userService.updateUserProfile(request)
        );
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<UserProfileResponseDto> getUserProfileById(
            @PathVariable String userId) {

        return ResponseEntity.ok(
                userService.getUserProfileById(userId)
        );
    }
    @GetMapping("/{userId}/validate")
    public ResponseEntity<Boolean> validateUser(@PathVariable("userId") String userId) {
        return ResponseEntity.ok(userService.existByUserId(userId));
    }
    @PostMapping("/service/profile")
    @ResponseStatus(HttpStatus.CREATED)
    public UserProfileResponseDto createProfile(
            @Valid @RequestBody CreateUserProfileRequest request) {

        return userService.createProfile(request);
    }
}
