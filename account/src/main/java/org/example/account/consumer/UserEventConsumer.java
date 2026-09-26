package org.example.account.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.account.dto.request.CreateAccountDto;
import org.example.account.enums.OwnerType;
import org.example.account.event.UserRegisteredEvent;
import org.example.account.service.AccountService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventConsumer {
    private final AccountService accountService;

    @KafkaListener(
            topics = "${application.kafka.topics.user-registered}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeUserRegisteredEvent(UserRegisteredEvent event){
        log.info("Handling user registered event for user: {}", event.getUserId());
        CreateAccountDto createAccountDto = CreateAccountDto.builder()
                .userId(event.getUserId())
                .ownerType(OwnerType.INDIVIDUAL.toString())
                .build();
        accountService.createAccount(createAccountDto);
        log.info("Account created for user: {}", event.getUserId());
    }
}
