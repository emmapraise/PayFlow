package org.example.auth.constants;

public final class MessageConstants {

    private MessageConstants() {
        // Prevent instantiation
    }

    // Success Messages
    public static final String USER_CREATED_SUCCESS = "User created successfully";
    public static final String USERS_RETRIEVED_SUCCESS = "Users retrieved successfully";
    public static final String USER_PROFILE_RETRIEVED_SUCCESS = "User profile retrieved successfully";
    public static final String USER_REGISTERED_SUCCESS = "User registered successfully";
    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String TOKEN_REFRESHED_SUCCESS = "Token refreshed successfully";

    // Validation & Conflict Error Messages
    public static final String EMAIL_ALREADY_EXISTS = "Email is already in use";
    public static final String USERNAME_ALREADY_EXISTS = "Username is already in use";
    public static final String PHONE_ALREADY_EXISTS = "Phone number is already in use";

    // Not Found Error Messages
    public static final String USER_NOT_FOUND = "User not found";
    public static final String RESOURCE_NOT_FOUND = "Requested resource not found";

    // Auth & Token Error Messages
    public static final String INVALID_CREDENTIALS = "Invalid email or password";
    public static final String INVALID_OR_EXPIRED_REFRESH_TOKEN = "Refresh token is expired or invalid";
    public static final String ACCESS_DENIED = "Access denied. Insufficient permissions";
    public static final String UNAUTHORIZED = "Unauthorized. Please authenticate";

    // Generic Messages
    public static final String INTERNAL_SERVER_ERROR = "An unexpected error occurred. Please try again later";
    public static final String VALIDATION_FAILED = "Validation failed for one or more fields";
}
