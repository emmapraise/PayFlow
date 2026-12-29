package org.example.account.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.account.dto.request.CreateAccountDto;
import org.example.account.enums.EventTypes;
import org.example.account.enums.InboxStatus;
import org.example.account.enums.OwnerType;
import org.example.account.event.UserRegisteredEvent;
import org.example.account.service.AccountService;
import org.example.account.service.InboxService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventConsumer {

    private final AccountService accountService;
    private final InboxService inboxService;

    @KafkaListener(
            topics = "${application.kafka.topics.user-registered}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    @Transactional
    public void consumeUserRegisteredEvent(UserRegisteredEvent event) {
        String messageId = event.getUserId();
        String eventType = EventTypes.USER_REGISTERED.name();

        if (inboxService.isAlreadyProcessed(messageId, eventType)) {
            log.warn("UserRegisteredEvent already processed for userId: {}. Skipping duplicate.", messageId);
            return;
        }

        try {
            log.info("Handling user registered event for user: {}", event.getUserId());
            CreateAccountDto createAccountDto = CreateAccountDto.builder()
                    .userId(event.getUserId())
                    .ownerType(OwnerType.INDIVIDUAL.toString())
                    .build();
            accountService.createAccount(createAccountDto);
            inboxService.saveInbox(messageId, eventType, event, InboxStatus.PROCESSED, null);
            log.info("Account created for user: {}", event.getUserId());
        } catch (DataIntegrityViolationException ex) {
            log.warn("Duplicate UserRegisteredEvent concurrently detected for userId: {}. Safely skipped.", messageId);
        }
    }
}

