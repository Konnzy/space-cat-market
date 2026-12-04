package com.market.spacecatmarket.infrastructure.persistence.jpa;

import com.market.spacecatmarket.infrastructure.persistence.entity.KafkaOrderEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KafkaOrderJpaRepository extends JpaRepository<KafkaOrderEntity, UUID> {
}
