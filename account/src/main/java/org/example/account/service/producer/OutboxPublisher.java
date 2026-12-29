package org.example.account.service.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.account.entity.Outbox;
import org.example.account.enums.EventTypes;
import org.example.account.enums.OutboxStatus;
import org.example.account.repository.OutboxRepository;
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

    @Value("${application.kafka.topics.account-deposited}")
    private String accountDepositedTopic;

    @Value("${application.kafka.topics.account-reserved}")
    private String accountReservedTopic;

    @Value("${application.kafka.topics.payment-reserved:payment.reserved}")
    private String paymentReservedTopic;

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> stringKafkaTemplate;

    @Scheduled(fixedRate = 10000)
    @Transactional
    public void publish() {
        List<Outbox> pendingEvents = outboxRepository.findTopByOutboxStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);
        if (pendingEvents.isEmpty()) {
            return;
        }

        for (Outbox event : pendingEvents) {
            try {
                String topic = resolveTopic(event.getEventType());
                if (topic == null) {
                    log.warn("No topic mapped for eventType: {}. Skipping eventId: {}", event.getEventType(), event.getEventId());
                    continue;
                }

                stringKafkaTemplate.send(topic, event.getEventId(), event.getPayload());

                event.setOutboxStatus(OutboxStatus.SENT);
                event.setProcessedAt(LocalDateTime.now());
                log.info("Successfully published outbox event {} of type [{}] to topic [{}]",
                        event.getEventId(), event.getEventType(), topic);
            } catch (Exception ex) {
                log.error("Error publishing outbox event {}: {}", event.getEventId(), ex.getMessage());
                event.setRetryCount(event.getRetryCount() + 1);
                if (event.getRetryCount() >= 3) {
                    event.setOutboxStatus(OutboxStatus.FAILED);
                }
            }
            outboxRepository.save(event);
        }
    }

    private String resolveTopic(String eventType) {
        if (EventTypes.ACCOUNT_DEPOSIT.name().equals(eventType)) {
            return accountDepositedTopic;
        } else if (EventTypes.ACCOUNT_RESERVED.name().equals(eventType)) {
            return accountReservedTopic;
        } else if (EventTypes.PAYMENT_RESERVED.name().equals(eventType)) {
            return paymentReservedTopic;
        }
        return null;
    }
}
