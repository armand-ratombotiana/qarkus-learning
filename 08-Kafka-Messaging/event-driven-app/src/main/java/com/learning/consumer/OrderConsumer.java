package com.learning.consumer;

import com.learning.model.OrderEvent;
import com.learning.model.NotificationEvent;
import com.learning.producer.NotificationProducer;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

/**
 * OrderConsumer consumes order events from Kafka and processes them.
 * It listens to the 'orders-in' channel and performs business logic.
 */
@ApplicationScoped
public class OrderConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderConsumer.class);

    @Inject
    NotificationProducer notificationProducer;

    /**
     * Consumes order events from Kafka and processes them.
     * For each order, it creates and publishes a notification event.
     *
     * @param orderEvent the order event to process
     * @return a Uni that completes when processing is done
     */
    @Incoming("orders-in")
    public Uni<Void> processOrderEvent(OrderEvent orderEvent) {
        LOGGER.info("Received order event: {}", orderEvent);

        // Validate order
        if (orderEvent.getOrderId() == null || orderEvent.getOrderId().isEmpty()) {
            LOGGER.error("Invalid order event: missing order ID");
            return Uni.createFrom().voidItem();
        }

        // Process order (simulate business logic)
        orderEvent.setStatus("PROCESSING");
        LOGGER.info("Processing order: {}", orderEvent.getOrderId());

        // Create notification event
        String notificationId = UUID.randomUUID().toString();
        String message = String.format("Your order %s has been received. Total: $%.2f", 
                orderEvent.getOrderId(), orderEvent.getTotalAmount());
        
        NotificationEvent notificationEvent = new NotificationEvent(
                notificationId,
                orderEvent.getOrderId(),
                orderEvent.getCustomerId(),
                "customer@example.com", // In real app, fetch from customer service
                message,
                "ORDER_CONFIRMATION"
        );

        // Publish notification
        return notificationProducer.publishNotificationEvent(notificationEvent)
                .invoke(() -> {
                    orderEvent.setStatus("CONFIRMED");
                    LOGGER.info("Order confirmed and notification sent: {}", orderEvent.getOrderId());
                })
                .onFailure().invoke(throwable -> {
                    orderEvent.setStatus("FAILED");
                    LOGGER.error("Failed to process order: {}", orderEvent.getOrderId(), throwable);
                });
    }
}