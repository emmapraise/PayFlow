package org.example.account.constants;

public final class MessageConstants {

    private MessageConstants() {
        // Prevent instantiation
    }

    // Success Messages
    public static final String ACCOUNT_CREATED_SUCCESS = "Account created successfully";
    public static final String ACCOUNTS_RETRIEVED_SUCCESS = "Accounts retrieved successfully";
    public static final String ACCOUNT_RETRIEVED_SUCCESS = "Account retrieved successfully";
    public static final String DEPOSIT_SUCCESS = "Deposit processed successfully";
    public static final String FUNDS_RESERVED_SUCCESS = "Funds reserved successfully";

    // Validation & Conflict Error Messages
    public static final String ACCOUNT_ALREADY_EXISTS = "Account already exists for this user";
    public static final String ACCOUNT_NUMBER_ALREADY_EXISTS = "Account number already exists";
    public static final String INVALID_DEPOSIT_AMOUNT = "Deposit amount must be greater than or equal to 0.01";
    public static final String INVALID_ACCOUNT_NUMBER = "Account number must be a valid 10-digit number";
    public static final String ACCOUNT_NUMBER_REQUIRED = "Account number is required";
    public static final String DEPOSIT_AMOUNT_REQUIRED = "Deposit amount is required";

    // Not Found Error Messages
    public static final String ACCOUNT_NOT_FOUND = "Account not found";
    public static final String USER_NOT_FOUND = "User not found";
    public static final String RESOURCE_NOT_FOUND = "Requested resource not found";

    // Business Rules & Account Status Error Messages
    public static final String ACCOUNT_NOT_ACTIVE = "Account is not active";
    public static final String INSUFFICIENT_FUNDS = "Insufficient available balance";

    // Generic Messages
    public static final String INTERNAL_SERVER_ERROR = "An unexpected error occurred. Please try again later";
    public static final String VALIDATION_FAILED = "Validation failed for one or more fields";
}
