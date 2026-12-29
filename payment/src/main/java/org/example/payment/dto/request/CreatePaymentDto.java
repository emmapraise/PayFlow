package org.example.payment.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CreatePaymentDto(
        @NotBlank(message = "User ID is required")
        @JsonProperty("user_id")
        String userId,

        @NotBlank(message = "Source account ID is required")
        @JsonProperty("source_account_id")
        String sourceAccountId,

        @NotBlank(message = "Destination account ID is required")
        @JsonProperty("destination_account_id")
        String destinationAccountId,

        @NotNull(message = "Payment amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than or equal to 0.01")
        @Digits(integer = 15, fraction = 2, message = "Amount must have at most 15 integer digits and 2 decimal places")
        BigDecimal amount,

        @NotBlank(message = "Currency is required")
        String currency,

        String description,

        @JsonProperty("idempotency_key")
        String idempotencyKey
) {
}
