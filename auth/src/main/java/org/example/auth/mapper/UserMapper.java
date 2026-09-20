package org.example.auth.mapper;

import org.example.auth.dto.request.CreateUserDto;
import org.example.auth.dto.response.UserResponseDto;
import org.example.auth.entity.User;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class UserMapper {

    public UserResponseDto toResponseDto(User user) {
        if (user == null) {
            return null;
        }

        return UserResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole() != null ? user.getRole().name() : null)
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public User toEntity(CreateUserDto dto, String encodedPassword) {
        if (dto == null) {
            return null;
        }

        return User.builder()
                .username(dto.getUsername())
                .password(encodedPassword)
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .role(dto.getRole())
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .createdBy("SYSTEM")
                .build();
    }
}
