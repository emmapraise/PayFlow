package org.example.account.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.account.constants.MessageConstants;
import org.example.account.dto.request.DepositDto;
import org.example.account.dto.request.CreateAccountDto;
import org.example.account.dto.request.ReserveFundsDto;
import org.example.account.dto.response.AccountResponse;
import org.example.account.entity.Account;
import org.example.account.entity.Outbox;
import org.example.account.enums.AccountStatus;
import org.example.account.enums.EventTypes;
import org.example.account.enums.InboxStatus;
import org.example.account.enums.OutboxStatus;
import org.example.account.event.AccountDepositedEvent;
import org.example.account.event.AccountReservedEvent;
import org.example.account.event.PaymentInitiatedEvent;
import org.example.account.event.PaymentReservedEvent;
import org.example.account.exception.AccountInactiveException;
import org.example.account.exception.InsufficientFundsException;
import org.example.account.exception.ResourceNotFoundException;
import org.example.account.mapper.AccountMapper;
import org.example.account.repository.AccountRepository;
import org.example.account.repository.OutboxRepository;
import org.example.account.service.AccountService;
import org.example.account.service.InboxService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    @Value("${account.bank-code}")
    private String bankCode;

    private final AccountRepository accountRepository;
    private final OutboxRepository outboxRepository;
    private final InboxService inboxService;
    private final AccountMapper accountMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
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

        // Write event to Outbox table
        saveAccountDepositedOutbox(savedAccount, dto.amount());

        log.info("Deposit of {} successful for account {}. New balance: {}", 
                dto.amount(), dto.accountNumber(), savedAccount.getAvailableBalance());
        return accountMapper.toResponseDto(savedAccount);
    }

    @Override
    @Transactional
    public AccountResponse reserveFunds(ReserveFundsDto dto) {
        Account account = accountRepository.findAccountByAccountNumber(dto.accountNumber())
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ACCOUNT_NOT_FOUND));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            log.warn("Reserve funds rejected: Account {} is not active. Status: {}", dto.accountNumber(), account.getStatus());
            throw new AccountInactiveException(MessageConstants.ACCOUNT_NOT_ACTIVE);
        }

        if (account.getAvailableBalance().compareTo(dto.amount()) < 0) {
            log.warn("Reserve funds rejected: Insufficient funds for account {}. Available: {}, Requested: {}",
                    dto.accountNumber(), account.getAvailableBalance(), dto.amount());
            throw new InsufficientFundsException(MessageConstants.INSUFFICIENT_FUNDS);
        }

        account.setAvailableBalance(account.getAvailableBalance().subtract(dto.amount()));
        account.setReservedBalance(account.getReservedBalance().add(dto.amount()));
        Account savedAccount = accountRepository.save(account);

        // Write event to Outbox table
        saveAccountReservedOutbox(savedAccount);

        log.info("Reserved {} successfully for account {}. Available: {}, Reserved: {}",
                dto.amount(), dto.accountNumber(), savedAccount.getAvailableBalance(), savedAccount.getReservedBalance());

        return accountMapper.toResponseDto(savedAccount);
    }

    @Override
    @Transactional
    public void handlePaymentInitiated(PaymentInitiatedEvent event) {
        log.info("Processing PaymentInitiatedEvent for paymentId: {}, sourceAccount: {}, amount: {}",
                event.getPaymentId(), event.getSourceAccountId(), event.getAmount());

        String messageId = event.getPaymentId();
        String eventType = EventTypes.PAYMENT_INITIATED.name();

        if (inboxService.isAlreadyProcessed(messageId, eventType)) {
            log.warn("PaymentInitiatedEvent already processed for paymentId: {}. Skipping duplicate.", messageId);
            return;
        }

        // Support looking up account by either primary key UUID (id) OR accountNumber
        Optional<Account> accountOpt = accountRepository.findById(event.getSourceAccountId())
                .or(() -> accountRepository.findAccountByAccountNumber(event.getSourceAccountId()));

        if (accountOpt.isEmpty()) {
            String reason = "Source account not found: " + event.getSourceAccountId();
            log.error("Cannot reserve funds: Source account not found by ID or account number: {}", event.getSourceAccountId());
            publishPaymentFailure(event, reason);
            inboxService.saveInbox(messageId, eventType, event, InboxStatus.PROCESSED, reason);
            return;
        }

        Account account = accountOpt.get();

        if (account.getStatus() != AccountStatus.ACTIVE) {
            log.warn("Cannot reserve funds: Account {} is not active. Status: {}", event.getSourceAccountId(), account.getStatus());
            publishPaymentFailure(event, MessageConstants.ACCOUNT_NOT_ACTIVE);
            inboxService.saveInbox(messageId, eventType, event, InboxStatus.PROCESSED, MessageConstants.ACCOUNT_NOT_ACTIVE);
            return;
        }

        if (account.getAvailableBalance().compareTo(event.getAmount()) < 0) {
            log.warn("Cannot reserve funds: Insufficient balance in account {}. Available: {}, Requested: {}",
                    event.getSourceAccountId(), account.getAvailableBalance(), event.getAmount());
            publishPaymentFailure(event, MessageConstants.INSUFFICIENT_FUNDS);
            inboxService.saveInbox(messageId, eventType, event, InboxStatus.PROCESSED, MessageConstants.INSUFFICIENT_FUNDS);
            return;
        }

        account.setAvailableBalance(account.getAvailableBalance().subtract(event.getAmount()));
        account.setReservedBalance(account.getReservedBalance().add(event.getAmount()));
        Account savedAccount = accountRepository.save(account);

        PaymentReservedEvent reservedEvent = PaymentReservedEvent.builder()
                .paymentId(event.getPaymentId())
                .userId(event.getUserId())
                .sourceAccountId(event.getSourceAccountId())
                .amount(event.getAmount())
                .currency(event.getCurrency())
                .status("FUNDS_RESERVED")
                .message("funds reserved")
                .build();

        saveOutbox("Payment", event.getPaymentId(), EventTypes.PAYMENT_RESERVED.name(), reservedEvent);
        inboxService.saveInbox(messageId, eventType, event, InboxStatus.PROCESSED, null);

        log.info("Funds reserved for paymentId: {}. Account {} new available: {}, reserved: {}",
                event.getPaymentId(), savedAccount.getAccountNumber(), savedAccount.getAvailableBalance(), savedAccount.getReservedBalance());
    }

    private void publishPaymentFailure(PaymentInitiatedEvent event, String reason) {
        PaymentReservedEvent failureEvent = PaymentReservedEvent.builder()
                .paymentId(event.getPaymentId())
                .userId(event.getUserId())
                .sourceAccountId(event.getSourceAccountId())
                .amount(event.getAmount())
                .currency(event.getCurrency())
                .status("FAILED")
                .message(reason)
                .build();

        saveOutbox("Payment", event.getPaymentId(), EventTypes.PAYMENT_RESERVED.name(), failureEvent);
    }

    private void saveAccountDepositedOutbox(Account account, BigDecimal amount) {
        AccountDepositedEvent event = AccountDepositedEvent.builder()
                .accountId(account.getId())
                .userId(account.getUserId())
                .accountNumber(account.getAccountNumber())
                .ownerType(account.getOwnerType())
                .depositedAmount(amount)
                .availableBalance(account.getAvailableBalance())
                .reservedBalance(account.getReservedBalance())
                .status(account.getStatus().name())
                .build();

        saveOutbox("Account", account.getId(), EventTypes.ACCOUNT_DEPOSIT.name(), event);
    }

    private void saveAccountReservedOutbox(Account account) {
        AccountReservedEvent event = AccountReservedEvent.builder()
                .accountId(account.getId())
                .userId(account.getUserId())
                .accountNumber(account.getAccountNumber())
                .ownerType(account.getOwnerType())
                .availableBalance(account.getAvailableBalance())
                .reservedBalance(account.getReservedBalance())
                .status(account.getStatus().name())
                .build();

        saveOutbox("Account", account.getId(), EventTypes.ACCOUNT_RESERVED.name(), event);
    }

    private void saveOutbox(String type, String eventId, String eventType, Object event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            Outbox outbox = Outbox.builder()
                    .type(type)
                    .eventId(eventId != null ? eventId : UUID.randomUUID().toString())
                    .eventType(eventType)
                    .payload(payload)
                    .outboxStatus(OutboxStatus.PENDING)
                    .retryCount(0)
                    .build();
            outboxRepository.save(outbox);
            log.info("Outbox record created for eventType: {}, eventId: {}", eventType, outbox.getEventId());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize outbox event payload for eventType: {}", eventType, e);
            throw new RuntimeException("Failed to serialize outbox event", e);
        }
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
