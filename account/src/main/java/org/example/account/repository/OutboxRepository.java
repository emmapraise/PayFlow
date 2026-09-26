package org.example.account.repository;

import org.example.account.entity.Outbox;
import org.example.account.enums.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<Outbox, String> {
    List<Outbox> findTopByOutboxStatusOrderByCreatedAtAsc(OutboxStatus status);
}
