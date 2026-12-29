package org.example.account.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.account.event.PaymentInitiatedEvent;
import org.example.account.service.AccountService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentInitiatedConsumer {

    private final AccountService accountService;

    @KafkaListener(
            topics = "${application.kafka.topics.payment-initiated:payment.initiated}",
            groupId = "${spring.kafka.consumer.group-id:account-service-group}"
    )
    public void consumePaymentInitiatedEvent(PaymentInitiatedEvent event) {
        log.info("Received PaymentInitiatedEvent for paymentId: {}, sourceAccount: {}, amount: {}",
                event.getPaymentId(), event.getSourceAccountId(), event.getAmount());

        try {
            accountService.handlePaymentInitiated(event);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            log.warn("Duplicate PaymentInitiatedEvent concurrently detected for paymentId: {}. Safely skipped.", event.getPaymentId());
        }
    }
}

