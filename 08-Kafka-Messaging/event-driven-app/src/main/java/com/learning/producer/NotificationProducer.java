package com.learning.producer;

import com.learning.model.NotificationEvent;
import io.smallrye.mutiny.Uni;
import io.smallrye.reactive.messaging.MutinyEmitter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * NotificationProducer is responsible for publishing notification events to Kafka.
 * It uses SmallRye Reactive Messaging to send events to the 'notifications-out' channel.
 */
@ApplicationScoped
public class NotificationProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationProducer.class);

    @Inject
    @Channel("notifications-out")
    MutinyEmitter<NotificationEvent> notificationEmitter;

    /**
     * Publishes a notification event to Kafka.
     *
     * @param notificationEvent the notification event to publish
     * @return a Uni that completes when the event is sent
     */
    public Uni<Void> publishNotificationEvent(NotificationEvent notificationEvent) {
        LOGGER.info("Publishing notification event: {}", notificationEvent);
        return notificationEmitter.send(notificationEvent)
                .invoke(() -> LOGGER.info("Notification event published successfully: {}", notificationEvent.getNotificationId()))
                .onFailure().invoke(throwable -> 
                    LOGGER.error("Failed to publish notification event: {}", notificationEvent.getNotificationId(), throwable)
                );
    }

    /**
     * Publishes a notification event and returns the event itself.
     *
     * @param notificationEvent the notification event to publish
     * @return a Uni containing the published notification event
     */
    public Uni<NotificationEvent> publishAndReturn(NotificationEvent notificationEvent) {
        LOGGER.info("Publishing notification event and returning: {}", notificationEvent);
        return notificationEmitter.send(notificationEvent)
                .replaceWith(notificationEvent)
                .invoke(() -> LOGGER.info("Notification event published and returned: {}", notificationEvent.getNotificationId()))
                .onFailure().invoke(throwable -> 
                    LOGGER.error("Failed to publish notification event: {}", notificationEvent.getNotificationId(), throwable)
                );
    }
}