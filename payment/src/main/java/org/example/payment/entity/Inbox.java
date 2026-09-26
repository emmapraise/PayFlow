package org.example.payment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.example.payment.enums.InboxStatus;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@AllArgsConstructor
@Table(name = "inboxes", uniqueConstraints = {
        @UniqueConstraint(name = "uk_inboxes_message_event", columnNames = {"message_id", "event_type"})
}, indexes = {
        @Index(name = "idx_inboxes_message_id", columnList = "message_id"),
        @Index(name = "idx_inboxes_status", columnList = "inbox_status")
})
public class Inbox extends BaseEntity {

    @Column(nullable = false, name = "message_id")
    private String messageId;

    @Column(nullable = false, name = "event_type")
    private String eventType;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Column(nullable = false, name = "inbox_status")
    @Enumerated(EnumType.STRING)
    private InboxStatus inboxStatus;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;
}
