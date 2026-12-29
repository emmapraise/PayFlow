package org.example.account.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.account.entity.Inbox;
import org.example.account.enums.InboxStatus;
import org.example.account.repository.InboxRepository;
import org.example.account.service.InboxService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class InboxServiceImpl implements InboxService {

    private final InboxRepository inboxRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public boolean isAlreadyProcessed(String messageId, String eventType) {
        return inboxRepository.existsByMessageIdAndEventTypeAndInboxStatus(
                messageId, eventType, InboxStatus.PROCESSED
        );
    }

    @Override
    @Transactional
    public void saveInbox(String messageId, String eventType, Object payload, InboxStatus status, String errorMessage) {
        String payloadJson = null;
        if (payload != null) {
            try {
                payloadJson = payload instanceof String ? (String) payload : objectMapper.writeValueAsString(payload);
            } catch (JsonProcessingException e) {
                log.warn("Failed to serialize inbox payload for messageId: {}, eventType: {}", messageId, eventType, e);
                payloadJson = payload.toString();
            }
        }

        Inbox inbox = inboxRepository.findByMessageIdAndEventType(messageId, eventType)
                .orElse(Inbox.builder()
                        .messageId(messageId)
                        .eventType(eventType)
                        .build());

        inbox.setPayload(payloadJson);
        inbox.setInboxStatus(status);
        inbox.setErrorMessage(errorMessage);
        if (status == InboxStatus.PROCESSED) {
            inbox.setProcessedAt(LocalDateTime.now());
        }

        inboxRepository.save(inbox);
        log.info("Inbox record saved for messageId: {}, eventType: {}, status: {}", messageId, eventType, status);
    }
}
