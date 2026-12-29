package org.example.payment.service.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.payment.constants.MessageConstants;
import org.example.payment.event.PaymentReservedEvent;
import org.example.payment.service.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final PaymentService paymentService;

    @KafkaListener(
            topics = "${application.kafka.topics.payment-reserved:payment.reserved}",
            groupId = "${spring.kafka.consumer.group-id:payment-service-group}"
    )
    public void consumePaymentReservedEvent(PaymentReservedEvent event) {
        log.info("Received PaymentReservedEvent for paymentId: {}, sourceAccount: {}",
                event.getPaymentId(), event.getSourceAccountId());
        try {
            paymentService.handlePaymentReserved(event);
            log.info("Payment {} updated successfully: {}", event.getPaymentId(), MessageConstants.FUNDS_RESERVED);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            log.warn("Duplicate PaymentReservedEvent concurrently detected for paymentId: {}. Safely skipped.", event.getPaymentId());
        }
    }
}

