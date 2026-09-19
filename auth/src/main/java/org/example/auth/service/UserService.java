package org.example.auth.service;

import org.example.auth.dto.request.CreateUserDto;
import org.example.auth.dto.response.UserResponseDto;

public interface UserService {
    UserResponseDto createUser(CreateUserDto request);
}
