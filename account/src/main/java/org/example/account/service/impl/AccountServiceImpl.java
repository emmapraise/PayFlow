package org.example.account.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.account.constants.MessageConstants;
import org.example.account.dto.request.DepositDto;
import org.example.account.dto.request.CreateAccountDto;
import org.example.account.dto.response.AccountResponse;
import org.example.account.entity.Account;
import org.example.account.enums.AccountStatus;
import org.example.account.exception.AccountInactiveException;
import org.example.account.exception.ResourceNotFoundException;
import org.example.account.mapper.AccountMapper;
import org.example.account.repository.AccountRepository;
import org.example.account.service.AccountService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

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
        Account account = accountRepository.findAccountByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ACCOUNT_NOT_FOUND));
        return accountMapper.toResponseDto(account);
    }

    @Override
    @Transactional
    public AccountResponse deposit(DepositDto dto) {
        Account account = accountRepository.findAccountByAccountNumber(dto.accountNumber())
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ACCOUNT_NOT_FOUND));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            log.warn("Deposit rejected: Account {} is not active. Status: {}", dto.accountNumber(), account.getStatus());
            throw new AccountInactiveException(MessageConstants.ACCOUNT_NOT_ACTIVE);
        }

        account.setAvailableBalance(account.getAvailableBalance().add(dto.amount()));
        Account savedAccount = accountRepository.save(account);
        log.info("Deposit of {} successful for account {}. New balance: {}", 
                dto.amount(), dto.accountNumber(), savedAccount.getAvailableBalance());
        return accountMapper.toResponseDto(savedAccount);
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
