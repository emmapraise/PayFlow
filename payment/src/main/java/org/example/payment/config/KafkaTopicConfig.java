package org.example.payment.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${application.kafka.topics.payment-initiated:payment.initiated}")
    private String paymentInitiatedTopic;

    @Value("${application.kafka.topics.payment-reserved:payment.reserved}")
    private String paymentReservedTopic;

    @Bean
    public NewTopic paymentInitiatedTopic() {
        return TopicBuilder
                .name(paymentInitiatedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic paymentReservedTopic() {
        return TopicBuilder
                .name(paymentReservedTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
