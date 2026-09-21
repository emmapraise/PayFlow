package org.example.account.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.account.dto.request.CreateAccountDto;
import org.example.account.dto.response.AccountResponse;
import org.example.account.entity.Account;
import org.example.account.mapper.AccountMapper;
import org.example.account.repository.AccountRepository;
import org.example.account.service.AccountService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    @Value("${account.bank-code}")
    private String bankCode;

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    @Override
    public AccountResponse createAccount(CreateAccountDto createAccountDto) {
        String accountNumber = generateAccountNumber();
        Account account = accountMapper.toEntity(createAccountDto, accountNumber);
        Account savedAccount = accountRepository.save(account);
        return accountMapper.toResponseDto(savedAccount);
    }

    @Override
    public List<AccountResponse> getUserAccounts(String userId) {
        return accountRepository.findAccountsByUserId(userId).stream().map(accountMapper::toResponseDto).toList();
    }

    @Override
    public AccountResponse getAccountByAccountNumber(String accountNumber) {
        Account account= accountRepository.findAccountByAccountNumber(accountNumber).orElseThrow();
        return accountMapper.toResponseDto(account);
    }

    private String generateAccountNumber() {
        String generatedNumber;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 7; i++) {
                sb.append(ThreadLocalRandom.current().nextInt(10)); // 0-9
            }
            generatedNumber = bankCode.concat(sb.toString());
        } while (accountRepository.existsByAccountNumber(generatedNumber));

        return generatedNumber;
    }
}
