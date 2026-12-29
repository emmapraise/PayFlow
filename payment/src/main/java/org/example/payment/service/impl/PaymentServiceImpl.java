package org.example.payment.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.payment.constants.MessageConstants;
import org.example.payment.dto.request.CreatePaymentDto;
import org.example.payment.dto.response.PaymentResponse;
import org.example.payment.entity.Outbox;
import org.example.payment.entity.Payment;
import org.example.payment.enums.EventTypes;
import org.example.payment.enums.InboxStatus;
import org.example.payment.enums.OutboxStatus;
import org.example.payment.enums.PaymentStatus;
import org.example.payment.event.PaymentInitiatedEvent;
import org.example.payment.event.PaymentReservedEvent;
import org.example.payment.exception.DuplicatePaymentException;
import org.example.payment.exception.ResourceNotFoundException;
import org.example.payment.mapper.PaymentMapper;
import org.example.payment.repository.OutboxRepository;
import org.example.payment.repository.PaymentRepository;
import org.example.payment.service.InboxService;
import org.example.payment.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OutboxRepository outboxRepository;
    private final InboxService inboxService;
    private final PaymentMapper paymentMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public PaymentResponse createPayment(CreatePaymentDto dto) {
        if (dto.idempotencyKey() != null && !dto.idempotencyKey().isBlank()) {
            if (paymentRepository.existsByIdempotencyKey(dto.idempotencyKey())) {
                log.warn("Duplicate payment request for idempotencyKey: {}", dto.idempotencyKey());
                throw new DuplicatePaymentException(MessageConstants.DUPLICATE_PAYMENT);
            }
        }

        String referenceId = generateReferenceId();

        Payment payment = Payment.builder()
                .userId(dto.userId())
                .sourceAccountId(dto.sourceAccountId())
                .destinationAccountId(dto.destinationAccountId())
                .amount(dto.amount())
                .currency(dto.currency())
                .description(dto.description())
                .idempotencyKey(dto.idempotencyKey())
                .referenceId(referenceId)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // Write to Outbox table
        savePaymentInitiatedOutbox(savedPayment);

        log.info("Payment created with ID: {}, reference: {}, status: {}", 
                savedPayment.getId(), referenceId, savedPayment.getPaymentStatus());

        return paymentMapper.toResponseDto(savedPayment);
    }

    @Override
    @Transactional
    public void handlePaymentReserved(PaymentReservedEvent event) {
        log.info("Received PaymentReservedEvent for paymentId: {}, sourceAccount: {}, status: {}", 
                event.getPaymentId(), event.getSourceAccountId(), event.getStatus());

        String messageId = event.getPaymentId();
        String eventType = EventTypes.PAYMENT_RESERVED.name();

        if (inboxService.isAlreadyProcessed(messageId, eventType)) {
            log.warn("PaymentReservedEvent already processed for paymentId: {}. Skipping duplicate.", messageId);
            return;
        }

        Payment payment = paymentRepository.findById(event.getPaymentId())
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.PAYMENT_NOT_FOUND));

        if ("FUNDS_RESERVED".equalsIgnoreCase(event.getStatus())) {
            payment.setPaymentStatus(PaymentStatus.FUNDS_RESERVED);
            log.info("Payment {} status updated to [{}]. {}", 
                    payment.getId(), payment.getPaymentStatus(), MessageConstants.FUNDS_RESERVED);
        } else {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            log.warn("Payment {} reservation failed: {}", payment.getId(), event.getMessage());
        }

        paymentRepository.save(payment);
        inboxService.saveInbox(messageId, eventType, event, InboxStatus.PROCESSED, null);
    }

    @Override
    public PaymentResponse getPaymentByReferenceId(String referenceId) {
        Payment payment = paymentRepository.findByReferenceId(referenceId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.PAYMENT_NOT_FOUND));
        return paymentMapper.toResponseDto(payment);
    }

    @Override
    public List<PaymentResponse> getPaymentsByUserId(String userId) {
        return paymentRepository.findByUserId(userId).stream()
                .map(paymentMapper::toResponseDto)
                .toList();
    }

    private void savePaymentInitiatedOutbox(Payment payment) {
        PaymentInitiatedEvent event = PaymentInitiatedEvent.builder()
                .paymentId(payment.getId())
                .userId(payment.getUserId())
                .sourceAccountId(payment.getSourceAccountId())
                .destinationAccountId(payment.getDestinationAccountId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .referenceId(payment.getReferenceId())
                .status(payment.getPaymentStatus().name())
                .build();

        try {
            String payload = objectMapper.writeValueAsString(event);
            Outbox outbox = Outbox.builder()
                    .type("Payment")
                    .eventId(payment.getId())
                    .eventType(EventTypes.PAYMENT_INITIATED.name())
                    .payload(payload)
                    .outboxStatus(OutboxStatus.PENDING)
                    .retryCount(0)
                    .build();

            outboxRepository.save(outbox);
            log.info("Outbox record created for eventType: {}, eventId: {}", outbox.getEventType(), outbox.getEventId());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize outbox event payload for payment: {}", payment.getId(), e);
            throw new RuntimeException("Failed to serialize outbox event", e);
        }
    }

    private String generateReferenceId() {
        return "PAY-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }
}
