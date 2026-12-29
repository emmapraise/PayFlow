package org.example.auth.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Schema(description = "Response payload containing public user details")
public class UserResponseDto {

    @Schema(description = "Unique user identifier (UUID)", example = "b4f8c2b7-8d34-4b51-93e1-8a964e5256e4")
    private String id;

    @Schema(description = "User's unique username", example = "john_doe")
    private String username;

    @Schema(description = "User's email address", example = "john.doe@example.com")
    private String email;

    @Schema(description = "User's phone number", example = "+2348012345678")
    private String phone;

    @Schema(description = "User's first name", example = "John")
    @JsonProperty("first_name")
    private String firstName;

    @Schema(description = "User's last name", example = "Doe")
    @JsonProperty("last_name")
    private String lastName;

    @Schema(description = "Assigned user role", example = "USER")
    private String role;

    @Schema(description = "Indicates whether the account is active", example = "true")
    private Boolean enabled;

    @Schema(description = "Timestamp when user was created", example = "2026-09-19T10:00:00")
    private LocalDateTime createdAt;
}
