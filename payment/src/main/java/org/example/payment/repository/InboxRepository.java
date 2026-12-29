package org.example.payment.repository;

import org.example.payment.entity.Inbox;
import org.example.payment.enums.InboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InboxRepository extends JpaRepository<Inbox, String> {

    Optional<Inbox> findByMessageIdAndEventType(String messageId, String eventType);

    boolean existsByMessageIdAndEventType(String messageId, String eventType);

    boolean existsByMessageIdAndEventTypeAndInboxStatus(String messageId, String eventType, InboxStatus inboxStatus);
}
