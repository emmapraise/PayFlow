package org.example.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.auth.constants.MessageConstants;
import org.example.auth.dto.request.CreateUserDto;
import org.example.auth.dto.request.LoginRequestDto;
import org.example.auth.dto.request.RefreshTokenRequestDto;
import org.example.auth.dto.response.ApiResponse;
import org.example.auth.dto.response.AuthResponseDto;
import org.example.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for user registration and authentication")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Register a new user", description = "Registers a new user, hashes their password, and returns a JWT access token.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "User registered successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid payload or user data already in use")
    })
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponseDto>> register(@Valid @RequestBody CreateUserDto request) {
        AuthResponseDto authResponse = authService.register(request);
        return new ResponseEntity<>(
                ApiResponse.success(authResponse, MessageConstants.USER_REGISTERED_SUCCESS),
                HttpStatus.CREATED
        );
    }

    @Operation(summary = "User login", description = "Authenticates user credentials and returns a signed JWT access token.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Authentication successful"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid email or password")
    })
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDto>> login(@Valid @RequestBody LoginRequestDto request) {
        AuthResponseDto authResponse = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(authResponse, MessageConstants.LOGIN_SUCCESS));
    }

    @Operation(summary = "Refresh access token", description = "Generates a new access token (and rotates refresh token) using a valid refresh token.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid or expired refresh token")
    })
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthResponseDto>> refreshToken(@Valid @RequestBody RefreshTokenRequestDto request) {
        AuthResponseDto authResponse = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success(authResponse, MessageConstants.TOKEN_REFRESHED_SUCCESS));
    }
}
