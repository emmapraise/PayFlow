package org.example.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.auth.enums.OutboxStatus;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
@Table(name = "outboxes")
@SuperBuilder
@AllArgsConstructor
public class Outbox extends BaseEntity {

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
