package com.learning.producer;

import com.learning.model.OrderEvent;
import io.smallrye.mutiny.Uni;
import io.smallrye.reactive.messaging.MutinyEmitter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * OrderProducer is responsible for publishing order events to Kafka.
 * It uses SmallRye Reactive Messaging to send events to the 'orders-out' channel.
 */
@ApplicationScoped
public class OrderProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderProducer.class);

    @Inject
    @Channel("orders-out")
    MutinyEmitter<OrderEvent> orderEmitter;

    /**
     * Publishes an order event to Kafka.
     *
     * @param orderEvent the order event to publish
     * @return a Uni that completes when the event is sent
     */
    public Uni<Void> publishOrderEvent(OrderEvent orderEvent) {
        LOGGER.info("Publishing order event: {}", orderEvent);
        return orderEmitter.send(orderEvent)
                .invoke(() -> LOGGER.info("Order event published successfully: {}", orderEvent.getOrderId()))
                .onFailure().invoke(throwable -> 
                    LOGGER.error("Failed to publish order event: {}", orderEvent.getOrderId(), throwable)
                );
    }

    /**
     * Publishes an order event and returns the event itself.
     *
     * @param orderEvent the order event to publish
     * @return a Uni containing the published order event
     */
    public Uni<OrderEvent> publishAndReturn(OrderEvent orderEvent) {
        LOGGER.info("Publishing order event and returning: {}", orderEvent);
        return orderEmitter.send(orderEvent)
                .replaceWith(orderEvent)
                .invoke(() -> LOGGER.info("Order event published and returned: {}", orderEvent.getOrderId()))
                .onFailure().invoke(throwable -> 
                    LOGGER.error("Failed to publish order event: {}", orderEvent.getOrderId(), throwable)
                );
    }
}