package org.example.payment.service;

import org.example.payment.enums.InboxStatus;

public interface InboxService {

    boolean isAlreadyProcessed(String messageId, String eventType);

    void saveInbox(String messageId, String eventType, Object payload, InboxStatus status, String errorMessage);
}
