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
public class AccountReservedEvent {
    private String accountId;
    private String userId;
    private String accountNumber;
    private String ownerType;
    private BigDecimal availableBalance;
    private BigDecimal reservedBalance;
    private String status;
}
