package org.example.account.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class PaymentReservedEvent {
    private String paymentId;
    private String userId;
    private String sourceAccountId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String message;
}
