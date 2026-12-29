package org.example.account.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import org.example.account.enums.AccountStatus;

import java.math.BigDecimal;

@Builder
public record AccountResponse(
        String id,
        @JsonProperty("user_id")
        String userId,
        @JsonProperty("owner_type")
        String ownerType,
        @JsonProperty("account_number")
        String accountNumber,
        String currency,
        @JsonProperty("available_balance")
        BigDecimal availableBalance,
        @JsonProperty("reserved_balance")
        BigDecimal reservedBalance,
        AccountStatus status
) {
}
