package org.example.auth.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.auth.constants.MessageConstants;
import org.example.auth.dto.request.CreateUserDto;
import org.example.auth.dto.request.LoginRequestDto;
import org.example.auth.dto.request.RefreshTokenRequestDto;
import org.example.auth.dto.response.AuthResponseDto;
import org.example.auth.dto.response.UserResponseDto;
import org.example.auth.entity.Outbox;
import org.example.auth.entity.User;
import org.example.auth.enums.OutboxStatus;
import org.example.auth.event.UserRegisteredEvent;
import org.example.auth.exception.InvalidTokenException;
import org.example.auth.exception.ResourceAlreadyExistsException;
import org.example.auth.exception.ResourceNotFoundException;
import org.example.auth.mapper.UserMapper;
import org.example.auth.repository.OutboxRepository;
import org.example.auth.repository.UserRepository;
import org.example.auth.service.AuthService;
import org.example.auth.service.JwtService;
import org.example.auth.service.producer.UserEventProducer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;
    private final UserEventProducer userEventProducer;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    @Override
    @Transactional
    public AuthResponseDto register(CreateUserDto request) {
        validateNewUser(request);

        String passwordHash = passwordEncoder.encode(request.getPassword());
        User user = userMapper.toEntity(request, passwordHash);
        user.setCreatedBy("SELF_REGISTRATION");

        User savedUser = userRepository.save(user);
        String accessToken = jwtService.generateToken(savedUser);
        String refreshToken = jwtService.generateRefreshToken(savedUser);

        sendEvent(savedUser);

        return AuthResponseDto.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .user(userMapper.toResponseDto(savedUser))
                .build();
    }

    private void sendEvent(User user) {
        UserRegisteredEvent userRegisteredEvent = UserRegisteredEvent.builder()
                .userId(user.getId())
                .firstName(user.getFirstName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .lastName(user.getLastName())
                .build();

        String payload = objectMapper.writeValueAsString(userRegisteredEvent);

        Outbox outbox = Outbox.builder()
                .type("User").eventId(user.getId()).eventType("User Registration").payload(payload).outboxStatus(OutboxStatus.PENDING).build();

        outboxRepository.save(outbox);
//        userEventProducer.sendUserRegisteredEvent(userRegisteredEvent);

    }

    @Override
    public AuthResponseDto login(LoginRequestDto request) {
        // 1. Authenticate user against database credentials via DaoAuthenticationProvider
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // 2. If authentication did not throw an exception, retrieve user from DB
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.USER_NOT_FOUND));

        // 3. Generate new Access and Refresh tokens
        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return AuthResponseDto.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .user(userMapper.toResponseDto(user))
                .build();
    }

    @Override
    public AuthResponseDto refreshToken(RefreshTokenRequestDto request) {
        String refreshToken = request.getRefreshToken();
        String userEmail = jwtService.extractUsername(refreshToken);

        if (userEmail == null) {
            throw new InvalidTokenException(MessageConstants.INVALID_OR_EXPIRED_REFRESH_TOKEN);
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.USER_NOT_FOUND));

        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new InvalidTokenException(MessageConstants.INVALID_OR_EXPIRED_REFRESH_TOKEN);
        }

        String newAccessToken = jwtService.generateToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);

        return AuthResponseDto.builder()
                .token(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .user(userMapper.toResponseDto(user))
                .build();
    }

    private void validateNewUser(CreateUserDto request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException(MessageConstants.EMAIL_ALREADY_EXISTS);
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResourceAlreadyExistsException(MessageConstants.USERNAME_ALREADY_EXISTS);
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new ResourceAlreadyExistsException(MessageConstants.PHONE_ALREADY_EXISTS);
        }
    }
}
