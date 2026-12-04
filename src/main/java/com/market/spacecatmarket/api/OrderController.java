package com.market.spacecatmarket.api;

import com.market.spacecatmarket.avro.OrderPlaced;
import com.market.spacecatmarket.avro.OrderPlacedItem;
import com.market.spacecatmarket.infrastructure.kafka.OrderProducer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class OrderController {
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final OrderProducer producer;

    public OrderController(OrderProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/orders")
    public ResponseEntity<OrderAccepted> placeOrder(@Valid @RequestBody OrderRequest request) {
        UUID orderId = UUID.randomUUID();
        var items = request.items().stream()
                .map(item -> new OrderPlacedItem(item.productId().toString(), item.quantity()))
                .toList();
        var order = new OrderPlaced(orderId.toString(), items, request.totalAmountMinor(), request.catNames());

        try {
            producer.sendOrder(order).get(15, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw publicationFailure(orderId, exception);
        } catch (ExecutionException | TimeoutException | org.springframework.kafka.KafkaException
                 | org.apache.kafka.common.KafkaException exception) {
            throw publicationFailure(orderId, exception);
        }

        return ResponseEntity.accepted().body(new OrderAccepted(orderId));
    }

    private ResponseStatusException publicationFailure(UUID orderId, Exception exception) {
        log.warn("Could not confirm publication of order {}", orderId, exception);
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Could not confirm order publication", exception);
    }

    public record OrderRequest(
            @NotEmpty List<@NotNull @Valid OrderItem> items,
            @Positive long totalAmountMinor,
            @NotEmpty List<@NotBlank @Size(max = 100) String> catNames) {
    }

    public record OrderItem(@NotNull UUID productId, @Positive int quantity) {
    }

    public record OrderAccepted(UUID orderId) {
    }
}
