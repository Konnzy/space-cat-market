package com.market.spacecatmarket.infrastructure.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "kafka_orders")
public class KafkaOrderEntity {
    @Id
    @Column(name = "order_id")
    private UUID id;

    @Version
    private Long version;

    @Column(name = "total_amount_minor", nullable = false)
    private long totalAmountMinor;

    @ElementCollection
    @CollectionTable(name = "kafka_order_items", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "position", nullable = false)
    private List<Item> items = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "kafka_order_cat_names", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "position", nullable = false)
    @Column(name = "cat_name", nullable = false, length = 100)
    private List<String> catNames = new ArrayList<>();

    protected KafkaOrderEntity() {
    }

    public KafkaOrderEntity(UUID id, long totalAmountMinor, List<Item> items, List<String> catNames) {
        this.id = id;
        this.totalAmountMinor = totalAmountMinor;
        this.items.addAll(items);
        this.catNames.addAll(catNames);
    }

    @Embeddable
    public record Item(@Column(name = "product_id", nullable = false) UUID productId,
                       @Column(name = "quantity", nullable = false) int quantity) {
    }
}
