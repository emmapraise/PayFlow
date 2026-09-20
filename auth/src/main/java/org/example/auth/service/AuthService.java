package org.example.auth.service;

import org.example.auth.dto.request.CreateUserDto;
import org.example.auth.dto.request.LoginRequestDto;
import org.example.auth.dto.request.RefreshTokenRequestDto;
import org.example.auth.dto.response.AuthResponseDto;

public interface AuthService {
    AuthResponseDto register(CreateUserDto request);
    AuthResponseDto login(LoginRequestDto request);
    AuthResponseDto refreshToken(RefreshTokenRequestDto request);
}
