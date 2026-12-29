package org.example.payment.repository;

import org.example.payment.entity.Payment;
import org.example.payment.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String> {
    Optional<Payment> findByReferenceId(String referenceId);
    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
    List<Payment> findByPaymentStatus(PaymentStatus paymentStatus);
    List<Payment> findByUserId(String userId);
    boolean existsByIdempotencyKey(String idempotencyKey);
}
