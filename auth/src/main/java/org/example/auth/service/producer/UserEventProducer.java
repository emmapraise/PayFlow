package org.example.auth.service.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.auth.event.UserRegisteredEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserEventProducer {
    private final KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate;

    @Value("${application.kafka.topics.user-registered}")
    private String userRegisteredTopic;

    public void sendUserRegisteredEvent(UserRegisteredEvent event) {
        log.info("Publishing registration event for user: {}", event.getEmail());

        // Using userId as key ensures all events for the same user go to the same partition
        kafkaTemplate.send(userRegisteredTopic, event.getUserId(), event);
    }

}
