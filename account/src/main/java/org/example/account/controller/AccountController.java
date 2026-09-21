package org.example.account.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.account.dto.request.CreateAccountDto;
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
        return new ResponseEntity<>(ApiResponse.success(accountService.createAccount(createAccountDto)), HttpStatus.CREATED);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getUserAccounts(@PathVariable String userId) {
        return new ResponseEntity<>(ApiResponse.success(accountService.getUserAccounts(userId)), HttpStatus.OK);
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccountByAccountNumber(@PathVariable String accountNumber) {
        return new ResponseEntity<>(ApiResponse.success(accountService.getAccountByAccountNumber(accountNumber)), HttpStatus.OK);
    }
}
