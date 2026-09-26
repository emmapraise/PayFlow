package org.example.payment.dto.response;

import lombok.Builder;
import org.example.payment.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record PaymentResponse(
        String id,
        String userId,
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount,
        PaymentStatus paymentStatus,
        String referenceId,
        String idempotencyKey,
        String currency,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
