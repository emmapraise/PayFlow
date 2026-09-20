package org.example.auth.service.producer;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.auth.entity.Outbox;
import org.example.auth.enums.OutboxStatus;
import org.example.auth.repository.OutboxRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {

    @Value("${application.kafka.topics.user-registered}")
    private String userRegisteredTopic;

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void publish() {
        List<Outbox> pendingEvents = outboxRepository.findTopByOutboxStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);
        for (Outbox event : pendingEvents) {
            try {
                kafkaTemplate.send(userRegisteredTopic, event.getEventId(), event.getPayload());

                event.setOutboxStatus(OutboxStatus.SENT);
                event.setProcessedAt(LocalDateTime.now());
            } catch (Exception ex) {
                log.error("Error publishing event {}: {}", event.getEventId(), ex.getMessage());
                event.setRetryCount(event.getRetryCount() + 1);
                if (event.getRetryCount() >= 3) {
                    event.setOutboxStatus(OutboxStatus.FAILED);
                }
            }
            outboxRepository.save(event);
        }
    }
}
