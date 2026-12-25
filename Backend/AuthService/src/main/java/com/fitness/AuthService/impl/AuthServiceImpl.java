package com.fitness.AuthService.impl;


import com.fitness.AuthService.config.AuthUtil;
import com.fitness.AuthService.exceptions.SignupCompensationException;
import com.fitness.AuthService.exceptions.UserAlreadyExistsException;
import com.fitness.AuthService.exceptions.UserProfileCreationException;
import com.fitness.AuthService.exceptions.UserServiceUnavailableException;
import com.fitness.AuthService.model.User;
import com.fitness.AuthService.model.domain.RoleType;
import com.fitness.AuthService.model.domain.UserStatus;
import com.fitness.AuthService.payload.request.CreateUserProfileRequest;
import com.fitness.AuthService.payload.request.LoginRequestDto;
import com.fitness.AuthService.payload.request.SignUpRequestDto;
import com.fitness.AuthService.payload.response.LoginResponseDto;
import com.fitness.AuthService.payload.response.SignupResponseDto;
import com.fitness.AuthService.payload.response.UserProfileResponseDto;
import com.fitness.AuthService.repository.UserRepository;
import com.fitness.AuthService.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Collections;
import java.util.HashSet;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;
    private final AuthenticationManager authenticationManager;
    private final AuthUtil authUtil;
    private final WebClient userServiceWebClient;

    @Transactional
    @Override
    public SignupResponseDto signup(SignUpRequestDto dto) {

        String email = dto.getEmail().trim().toLowerCase();

        // 1. Duplicate email validation
        if (userRepository.findByEmail(email).isPresent()) {
            throw new UserAlreadyExistsException(
                    "Account already exists with this email"
            );
        }

        // 2. Generate username
        String cleanName = dto.getFirstName()
                .trim()
                .replaceAll("\\s+", "");

        String username = cleanName + "_" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 6)
                        .toUpperCase();

        // 3. Create Auth User
        User user = new User();

        user.setUsername(username);
        user.setEmail(email);
        user.setStatus(UserStatus.ACTIVE);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(new HashSet<>(
                Collections.singleton(RoleType.USER)
        ));

        // 4. Save user in Auth DB
        User savedUser = userRepository.save(user);

        log.info("Auth user created successfully. userId={}",
                savedUser.getId());

        // 5. Generate JWT
        String token = authUtil.generateAccessToken(savedUser);

        // 6. Prepare profile request
        CreateUserProfileRequest profileRequest =
                modelMapper.map(dto, CreateUserProfileRequest.class);

        profileRequest.setUserId(savedUser.getId());

        // 7. Call User Service
        try {

            UserProfileResponseDto profileResponse =
                    userServiceWebClient.post()
                            .uri("/api/users/service/profile")
                            .header(
                                    HttpHeaders.AUTHORIZATION,
                                    "Bearer " + token
                            )
                            .bodyValue(profileRequest)
                            .retrieve()
                            .onStatus(
                                    HttpStatusCode::isError,
                                    clientResponse ->
                                            clientResponse.bodyToMono(String.class)
                                                    .defaultIfEmpty("No error details")
                                                    .map(error ->
                                                            new UserProfileCreationException(
                                                                    "User Service rejected profile creation: "
                                                                            + clientResponse.statusCode()
                                                            )
                                                    )
                            )
                            .bodyToMono(UserProfileResponseDto.class)
                            .block();

            if (profileResponse == null) {
                throw new UserProfileCreationException(
                        "User Service returned an empty profile response"
                );
            }

            log.info("Profile created successfully. userId={}",
                    savedUser.getId());

            // 8. Prepare final response
            SignupResponseDto response =
                    modelMapper.map(savedUser, SignupResponseDto.class);

            response.setFirstName(profileResponse.getFirstName());
            response.setLastName(profileResponse.getLastName());
            response.setJwt(token);

            return response;

        } catch (WebClientRequestException ex) {

            // Network failure / connection refused / timeout
            compensateUserCreation(savedUser.getId());

            log.error(
                    "User Service communication failed. userId={}",
                    savedUser.getId(),
                    ex
            );

            throw new UserServiceUnavailableException(
                    "Unable to communicate with User Service. Please try again."
            );

        } catch (WebClientResponseException ex) {

            // User Service returned 4xx or 5xx
            compensateUserCreation(savedUser.getId());

            log.error(
                    "User Service returned error. status={}, userId={}",
                    ex.getStatusCode(),
                    savedUser.getId()
            );

            throw new UserProfileCreationException(
                    "Profile creation failed. Please try again."
            );

        } catch (UserProfileCreationException ex) {

            compensateUserCreation(savedUser.getId());

            throw ex;
        }
    }

    // 9. Compensation logic
    private void compensateUserCreation(String userId) {

        try {

            userRepository.deleteById(userId);

            log.warn(
                    "Compensation successful. Auth user deleted. userId={}",
                    userId
            );

        } catch (Exception ex) {

            log.error(
                    "CRITICAL: Compensation failed. Manual reconciliation required. userId={}",
                    userId,
                    ex
            );

            throw new SignupCompensationException(
                    "Signup failed and account cleanup requires reconciliation."
            );
        }
    }

    @Override
    public LoginResponseDto login(LoginRequestDto dto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            dto.getEmail().trim().toLowerCase(),
                            dto.getPassword()
                    )
            );

            User user = (User) authentication.getPrincipal();

            String token = authUtil.generateAccessToken(user);

            return new LoginResponseDto(
                    user.getId(),
                    token
            );

        } catch (BadCredentialsException e) {
            throw new RuntimeException("Invalid email or password");
        }
    }
}
