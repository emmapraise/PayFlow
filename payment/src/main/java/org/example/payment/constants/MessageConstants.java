package org.example.payment.constants;

public final class MessageConstants {

    private MessageConstants() {
        // Prevent instantiation
    }

    // Success Messages
    public static final String PAYMENT_CREATED_SUCCESS = "Payment created successfully";
    public static final String PAYMENT_RETRIEVED_SUCCESS = "Payment retrieved successfully";
    public static final String FUNDS_RESERVED = "funds reserved";

    // Validation & Error Messages
    public static final String PAYMENT_NOT_FOUND = "Payment not found";
    public static final String DUPLICATE_PAYMENT = "Payment with this idempotency key already exists";
    public static final String INVALID_PAYMENT_AMOUNT = "Payment amount must be greater than or equal to 0.01";
    public static final String USER_ID_REQUIRED = "User ID is required";
    public static final String SOURCE_ACCOUNT_REQUIRED = "Source account ID is required";
    public static final String DESTINATION_ACCOUNT_REQUIRED = "Destination account ID is required";
    public static final String AMOUNT_REQUIRED = "Payment amount is required";
    public static final String CURRENCY_REQUIRED = "Currency is required";

    // Generic Messages
    public static final String VALIDATION_FAILED = "Validation failed for one or more fields";
    public static final String INTERNAL_SERVER_ERROR = "An unexpected error occurred. Please try again later";
}
