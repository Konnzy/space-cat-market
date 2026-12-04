package com.market.spacecatmarket.infrastructure.kafka;

import com.market.spacecatmarket.avro.OrderPlaced;
import java.util.concurrent.CompletableFuture;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

@Component
public class OrderProducer {
    private final KafkaTemplate<String, OrderPlaced> kafka;
    private final String topic;

    public OrderProducer(KafkaTemplate<String, OrderPlaced> kafka,
                         @Value("${app.kafka.order-placed-topic}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    public CompletableFuture<SendResult<String, OrderPlaced>> sendOrder(OrderPlaced order) {
        return kafka.send(topic, order.getOrderId(), order);
    }
}
