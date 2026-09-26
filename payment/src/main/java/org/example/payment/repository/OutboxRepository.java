package org.example.payment.repository;

import org.example.payment.entity.Outbox;
import org.example.payment.enums.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<Outbox, String> {
    List<Outbox> findTopByOutboxStatusOrderByCreatedAtAsc(OutboxStatus status);
}
