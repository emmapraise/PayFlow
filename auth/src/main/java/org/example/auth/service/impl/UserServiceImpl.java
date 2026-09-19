package org.example.auth.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.auth.dto.request.CreateUserDto;
import org.example.auth.dto.response.UserResponseDto;
import org.example.auth.entity.User;
import org.example.auth.repository.UserRepository;
import org.example.auth.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponseDto createUser(CreateUserDto request) {
        validateRequest(request);
        String passwordHash = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordHash)
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(request.getRole())
                .createdAt(LocalDateTime.now())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .build();

        User savedUser = userRepository.save(user);

        return mapToResponseDto(savedUser);
    }

    @Override
    public List<UserResponseDto> findAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    public UserResponseDto getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();
        return mapToResponseDto(user);
    }

    private void validateRequest(CreateUserDto request) {
        if (userRepository.existsByEmail(request.getEmail()))
            throw new  IllegalArgumentException("Email already in use: ".concat(request.getEmail()));
        if (userRepository.existsByUsername(request.getUsername()))
            throw new  IllegalArgumentException("Username already in use: ".concat(request.getUsername()));
        if (userRepository.existsByPhone(request.getPhone()))
            throw new  IllegalArgumentException("Phone already in use: ".concat(request.getPhone()));
    }

    private UserResponseDto mapToResponseDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(String.valueOf(user.getRole()))
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
