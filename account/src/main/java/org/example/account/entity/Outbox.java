package org.example.account.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.example.account.enums.OutboxStatus;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@AllArgsConstructor
@Table(name = "outboxes", indexes = {
        @Index(name = "idx_outboxes_event_id", columnList = "event_id")
})
public class Outbox extends BaseEntity{
    @Column(nullable = false)
    private String type;

    @Column(nullable = false, name = "event_id")
    private String eventId;
    @Column(nullable = false, name = "event_type")
    private String eventType;
    @Column(nullable = false)
    private String payload;

    @Column(nullable = false, name = "outbox_status")
    @Enumerated(EnumType.STRING)
    private OutboxStatus outboxStatus;

    @Column(nullable = false, name = "retry_count")
    private int retryCount;
    @Column(name = "processed_at")
    private LocalDateTime processedAt;
}
