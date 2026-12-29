package org.example.auth.service;

import org.example.auth.dto.request.CreateUserDto;
import org.example.auth.dto.response.UserResponseDto;

import java.util.List;

public interface UserService {
    UserResponseDto createUser(CreateUserDto request);
    List<UserResponseDto> findAllUsers();
    UserResponseDto getCurrentUser();
}
