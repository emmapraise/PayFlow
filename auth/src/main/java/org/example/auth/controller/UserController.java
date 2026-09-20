package org.example.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.auth.constants.MessageConstants;
import org.example.auth.dto.request.CreateUserDto;
import org.example.auth.dto.response.ApiResponse;
import org.example.auth.dto.response.UserResponseDto;
import org.example.auth.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
@Tag(name = "User Management", description = "Endpoints for creating and managing users")
public class UserController {
    private final UserService userService;

    @Operation(summary = "Create a new user", description = "Validates uniqueness of email, username, and phone, then creates a new user account.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "User created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request payload or duplicate user data")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponseDto>> createUser(@Valid @RequestBody CreateUserDto createUserDto) {
        return new ResponseEntity<>(
                ApiResponse.success(userService.createUser(createUserDto), MessageConstants.USER_CREATED_SUCCESS),
                HttpStatus.CREATED
        );
    }

    @Operation(summary = "Get all users", description = "Retrieves a list of all registered users.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Users retrieved successfully")
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(userService.findAllUsers(), MessageConstants.USERS_RETRIEVED_SUCCESS));
    }

    @Operation(summary = "Get login user", description = "Retrieves current login user information")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User retrieved successfully")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponseDto>> getCurrentUser(){
        return ResponseEntity.ok(ApiResponse.success(userService.getCurrentUser(), MessageConstants.USER_PROFILE_RETRIEVED_SUCCESS));
    }
}
