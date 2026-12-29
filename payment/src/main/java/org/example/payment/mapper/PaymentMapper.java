package org.example.payment.mapper;

import org.example.payment.dto.response.PaymentResponse;
import org.example.payment.entity.Payment;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentResponse toResponseDto(Payment payment) {
        if (payment == null) {
            return null;
        }

        return PaymentResponse.builder()
                .id(payment.getId())
                .userId(payment.getUserId())
                .sourceAccountId(payment.getSourceAccountId())
                .destinationAccountId(payment.getDestinationAccountId())
                .amount(payment.getAmount())
                .paymentStatus(payment.getPaymentStatus())
                .referenceId(payment.getReferenceId())
                .idempotencyKey(payment.getIdempotencyKey())
                .currency(payment.getCurrency())
                .description(payment.getDescription())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
