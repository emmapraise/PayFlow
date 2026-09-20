package org.example.auth.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${application.kafka.topics.user-registered}")
    private String topic;

    @Bean
    public NewTopic userRegisteredTopic() {
        return TopicBuilder.name(topic)
                .partitions(3)       // Distributes load across 3 partitions
                .replicas(1)
                .build();
    }
}
