package com.market.spacecatmarket.infrastructure.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration(proxyBeanMethods = false)
class OrderKafkaConfiguration {

    @Bean
    NewTopic orderPlacedTopic(@Value("${app.kafka.order-placed-topic}") String topic) {
        return TopicBuilder.name(topic).partitions(1).replicas(1).build();
    }

    @Bean
    DefaultErrorHandler orderKafkaErrorHandler() {
        // Keep uncommitted orders available while the database is temporarily unavailable.
        var handler = new DefaultErrorHandler(new FixedBackOff(2_000, FixedBackOff.UNLIMITED_ATTEMPTS));
        handler.addNotRetryableExceptions(IllegalArgumentException.class, DataIntegrityViolationException.class);
        return handler;
    }
}
