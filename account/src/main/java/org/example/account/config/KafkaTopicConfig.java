package org.example.account.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    @Value("${application.kafka.topics.account-reserved}")
    private String accountReservedTopic;

    @Value("${application.kafka.topics.account-deposited}")
    private String accountDepositedTopic;

    @Value("${application.kafka.topics.payment-initiated:payment.initiated}")
    private String paymentInitiatedTopic;

    @Value("${application.kafka.topics.payment-reserved:payment.reserved}")
    private String paymentReservedTopic;

    @Bean
    public NewTopic AccountReservedTopic(){
        return TopicBuilder
                .name(accountReservedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic AccountDepositedTopic(){
        return TopicBuilder
                .name(accountDepositedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic PaymentInitiatedTopic(){
        return TopicBuilder
                .name(paymentInitiatedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic PaymentReservedTopic(){
        return TopicBuilder
                .name(paymentReservedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
