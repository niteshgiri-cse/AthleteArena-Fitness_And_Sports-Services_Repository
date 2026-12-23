package com.fitness.AuthService.impl;


import com.fitness.AuthService.config.AuthUtil;
import com.fitness.AuthService.model.User;
import com.fitness.AuthService.model.domain.RoleType;
import com.fitness.AuthService.model.domain.UserStatus;
import com.fitness.AuthService.payload.request.LoginRequestDto;
import com.fitness.AuthService.payload.request.SignUpRequestDto;
import com.fitness.AuthService.payload.response.LoginResponseDto;
import com.fitness.AuthService.payload.response.SignupResponseDto;
import com.fitness.AuthService.repository.UserRepository;
import com.fitness.AuthService.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;
    private final AuthenticationManager authenticationManager;
    private final AuthUtil authUtil;

    @Transactional
    @Override
    public SignupResponseDto signup(SignUpRequestDto dto) {

        String email = dto.getEmail().trim().toLowerCase();

        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("User already exists");
        }

        String cleanName = dto.getName().trim().replaceAll("\\s+", "");
        String username = cleanName + "_" +
                UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        User user = new User();
        user.setName(dto.getName().trim());
        user.setUsername(username);
        user.setEmail(email);
        user.setStatus(UserStatus.ACTIVE);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRoles(new HashSet<>(Collections.singleton(RoleType.USER)));

        User savedUser = userRepository.save(user);

        String token = authUtil.generateAccessToken(savedUser);

        SignupResponseDto response = modelMapper.map(savedUser, SignupResponseDto.class);
        response.setJwt(token);

        return response;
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
