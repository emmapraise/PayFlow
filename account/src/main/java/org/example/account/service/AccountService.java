package org.example.account.service;

import org.example.account.dto.request.DepositDto;
import org.example.account.dto.request.CreateAccountDto;
import org.example.account.dto.request.ReserveFundsDto;
import org.example.account.dto.response.AccountResponse;
import org.example.account.event.PaymentInitiatedEvent;

import java.util.List;

public interface AccountService {
    AccountResponse createAccount(CreateAccountDto createAccountDto);

    List<AccountResponse> getUserAccounts(String userId);

    AccountResponse getAccountByAccountNumber(String accountNumber);

    AccountResponse deposit(DepositDto dto);

    AccountResponse reserveFunds(ReserveFundsDto dto);

    void handlePaymentInitiated(PaymentInitiatedEvent event);
}
