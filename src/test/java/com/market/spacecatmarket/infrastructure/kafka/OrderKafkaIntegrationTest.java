package com.market.spacecatmarket.infrastructure.kafka;

import com.market.spacecatmarket.avro.OrderPlaced;
import com.market.spacecatmarket.avro.OrderPlacedItem;
import io.confluent.kafka.schemaregistry.testutil.MockSchemaRegistry;
import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.kafka.properties[schema.registry.url]=mock://order-kafka-test")
@AutoConfigureMockMvc
@EmbeddedKafka(topics = "order-placed", partitions = 1, bootstrapServersProperty = "spring.kafka.bootstrap-servers")
@DirtiesContext
@Testcontainers
class OrderKafkaIntegrationTest {
    private static final String TOPIC = "order-placed";
    private static final UUID FIRST_PRODUCT = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID SECOND_PRODUCT = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17.6-alpine");

    @Autowired OrderProducer producer;
    @Autowired KafkaTemplate<String, OrderPlaced> kafka;
    @Autowired EmbeddedKafkaBroker broker;
    @Autowired JdbcTemplate jdbc;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void producerPublishesOrderWithItsIdAsKeyAndRegistersAvroSchema() throws Exception {
        var order = order(3998L);
        Map<String, Object> properties = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString(),
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class,
                "schema.registry.url", "mock://order-kafka-test",
                "specific.avro.reader", true);

        try (var reader = new KafkaConsumer<String, OrderPlaced>(properties)) {
            var partition = new TopicPartition(TOPIC, 0);
            var partitions = List.of(partition);
            reader.assign(partitions);
            reader.seekToEnd(partitions);
            reader.position(partition);

            producer.sendOrder(order).get(15, TimeUnit.SECONDS);
            var record = KafkaTestUtils.getSingleRecord(reader, TOPIC, Duration.ofSeconds(10));

            assertThat(record.key()).isEqualTo(order.getOrderId());
            assertThat(record.value()).isEqualTo(order);
            assertThat(MockSchemaRegistry.getClientForScope("order-kafka-test").getAllVersions(TOPIC + "-value"))
                    .containsExactly(1);
        }
    }

    @Test
    void consumerPersistsOrderAndKeepsOriginalOnRedelivery() throws Exception {
        var order = order(3998L);
        kafka.send(TOPIC, order.getOrderId(), order).get(15, TimeUnit.SECONDS);

        var redelivery = new OrderPlaced(order.getOrderId(), order.getItems(), 9999L, List.of("Replacement"));
        kafka.send(TOPIC, order.getOrderId(), redelivery).get(15, TimeUnit.SECONDS);

        // This record follows the redelivery in the same partition.
        var followingOrder = order(1200L);
        kafka.send(TOPIC, followingOrder.getOrderId(), followingOrder).get(15, TimeUnit.SECONDS);
        awaitTotal(UUID.fromString(followingOrder.getOrderId()), 1200L);

        UUID orderId = UUID.fromString(order.getOrderId());
        assertThat(total(orderId)).isEqualTo(3998L);
        assertThat(jdbc.query("""
                SELECT product_id, quantity FROM kafka_order_items WHERE order_id = ? ORDER BY position
                """, (rs, row) -> new OrderPlacedItem(rs.getString("product_id"), rs.getInt("quantity")), orderId))
                .containsExactlyElementsOf(order.getItems());
        assertThat(jdbc.queryForList("""
                SELECT cat_name FROM kafka_order_cat_names WHERE order_id = ? ORDER BY position
                """, String.class, orderId)).containsExactly("Cosmo", "Luna");
    }

    @Test
    void postOrdersAcceptsRequestAndPersistsThePublishedOrder() throws Exception {
        var response = mvc.perform(post("/orders").contentType(APPLICATION_JSON).content("""
                {
                  "items": [{"productId": "%s", "quantity": 2}],
                  "totalAmountMinor": 3998,
                  "catNames": ["Cosmo", "Luna"]
                }
                """.formatted(FIRST_PRODUCT)))
                .andExpect(status().isAccepted()).andReturn().getResponse();

        UUID orderId = UUID.fromString(mapper.readTree(response.getContentAsString()).get("orderId").asText());
        awaitTotal(orderId, 3998L);
    }

    @Test
    void postOrdersRejectsInvalidItemsAmountAndCatNames() throws Exception {
        mvc.perform(post("/orders").contentType(APPLICATION_JSON).content("""
                {
                  "items": [{"productId": "%s", "quantity": 0}],
                  "totalAmountMinor": -1,
                  "catNames": [" "]
                }
                """.formatted(FIRST_PRODUCT)))
                .andExpect(status().isBadRequest());
    }

    private OrderPlaced order(long totalAmountMinor) {
        return new OrderPlaced(UUID.randomUUID().toString(), List.of(
                new OrderPlacedItem(FIRST_PRODUCT.toString(), 2),
                new OrderPlacedItem(SECOND_PRODUCT.toString(), 1)),
                totalAmountMinor, List.of("Cosmo", "Luna"));
    }

    private void awaitTotal(UUID orderId, long expected) {
        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> assertThat(total(orderId)).isEqualTo(expected));
    }

    private Long total(UUID orderId) {
        return jdbc.queryForList("SELECT total_amount_minor FROM kafka_orders WHERE order_id = ?", Long.class, orderId)
                .stream().findFirst().orElse(null);
    }
}
