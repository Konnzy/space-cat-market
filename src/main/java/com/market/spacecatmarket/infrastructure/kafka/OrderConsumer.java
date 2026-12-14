package com.market.spacecatmarket.infrastructure.kafka;

import com.market.spacecatmarket.avro.OrderPlaced;
import com.market.spacecatmarket.infrastructure.persistence.entity.KafkaOrderEntity;
import com.market.spacecatmarket.infrastructure.persistence.jpa.KafkaOrderJpaRepository;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderConsumer {
    private final KafkaOrderJpaRepository orders;

    public OrderConsumer(KafkaOrderJpaRepository orders) {
        this.orders = orders;
    }

    @KafkaListener(topics = "${app.kafka.order-placed-topic}")
    @Transactional
    public void consumeOrder(OrderPlaced event) {
        UUID orderId = UUID.fromString(event.getOrderId());
        if (orders.existsById(orderId)) {
            return;
        }

        var items = event.getItems().stream()
                .map(item -> new KafkaOrderEntity.Item(UUID.fromString(item.getProductId()), item.getQuantity()))
                .toList();
        orders.save(new KafkaOrderEntity(orderId, event.getTotalAmountMinor(), items, event.getCatNames()));
    }
}
