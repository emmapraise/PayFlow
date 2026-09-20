package org.example.auth.repository;

import org.example.auth.entity.Outbox;
import org.example.auth.enums.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<Outbox, String> {
    List<Outbox> findTopByOutboxStatusOrderByCreatedAtAsc(OutboxStatus status);
}
