package org.example.account.service;

import org.example.account.enums.InboxStatus;

public interface InboxService {

    boolean isAlreadyProcessed(String messageId, String eventType);

    void saveInbox(String messageId, String eventType, Object payload, InboxStatus status, String errorMessage);
}
