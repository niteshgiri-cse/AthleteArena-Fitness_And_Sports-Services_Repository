package com.fitness.AuthService.service;


import com.fitness.AuthService.payload.request.LoginRequestDto;
import com.fitness.AuthService.payload.request.SignUpRequestDto;
import com.fitness.AuthService.payload.response.LoginResponseDto;
import com.fitness.AuthService.payload.response.SignupResponseDto;

public interface AuthService {
    public SignupResponseDto signup(SignUpRequestDto dto);

    public LoginResponseDto login(LoginRequestDto dto);
}
