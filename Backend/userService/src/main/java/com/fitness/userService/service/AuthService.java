package com.fitness.userService.service;

import com.fitness.userService.dto.request.LoginRequestDto;
import com.fitness.userService.dto.request.SignUpRequestDto;
import com.fitness.userService.dto.response.LoginResponseDto;
import com.fitness.userService.dto.response.SignupResponseDto;

public interface AuthService {
    public SignupResponseDto signup(SignUpRequestDto dto);

    public LoginResponseDto login(LoginRequestDto dto);
}
