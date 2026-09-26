package org.example.account.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.account.constants.MessageConstants;
import org.example.account.dto.request.DepositDto;
import org.example.account.dto.request.CreateAccountDto;
import org.example.account.dto.request.ReserveFundsDto;
import org.example.account.dto.response.ApiResponse;
import org.example.account.dto.response.AccountResponse;
import org.example.account.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponse>> create(@Valid @RequestBody CreateAccountDto createAccountDto) {
        return new ResponseEntity<>(ApiResponse.success(accountService.createAccount(createAccountDto), MessageConstants.ACCOUNT_CREATED_SUCCESS), HttpStatus.CREATED);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getUserAccounts(@PathVariable String userId) {
        return new ResponseEntity<>(ApiResponse.success(accountService.getUserAccounts(userId), MessageConstants.ACCOUNTS_RETRIEVED_SUCCESS), HttpStatus.OK);
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccountByAccountNumber(@PathVariable String accountNumber) {
        return new ResponseEntity<>(ApiResponse.success(accountService.getAccountByAccountNumber(accountNumber), MessageConstants.ACCOUNT_RETRIEVED_SUCCESS), HttpStatus.OK);
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<AccountResponse>> deposit(@Valid @RequestBody DepositDto dto) {
        return new ResponseEntity<>(ApiResponse.success(accountService.deposit(dto), MessageConstants.DEPOSIT_SUCCESS), HttpStatus.OK);
    }

    @PostMapping("/reserve")
    public ResponseEntity<ApiResponse<AccountResponse>> reserve(@Valid @RequestBody ReserveFundsDto dto) {
        return new ResponseEntity<>(ApiResponse.success(accountService.reserveFunds(dto), MessageConstants.FUNDS_RESERVED_SUCCESS), HttpStatus.OK);
    }
}
