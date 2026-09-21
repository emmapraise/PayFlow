package org.example.account.mapper;

import org.example.account.dto.request.CreateAccountDto;
import org.example.account.dto.response.AccountResponse;
import org.example.account.entity.Account;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {
    @Value("${account.currency}")
    private String currency;

    public AccountResponse toResponseDto(Account account) {
        if (account == null) {
            return null;
        }

        return AccountResponse.builder()
                .id(account.getId())
                .userId(account.getUserId())
                .ownerType(account.getOwnerType())
                .accountNumber(account.getAccountNumber())
                .currency(account.getCurrency())
                .availableBalance(account.getAvailableBalance())
                .reservedBalance(account.getReservedBalance())
                .status(account.getStatus())
                .build();
    }

    public Account toEntity(CreateAccountDto dto, String accountNumber) {
        if (dto == null) {
            return null;
        }

        return Account.builder()
                .accountNumber(accountNumber)
                .currency(currency)
                .userId(dto.userId())
                .ownerType(dto.ownerType())
                .build();
    }
}
