package com.learning.sse;

import com.learning.model.Notification;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.operators.multi.processors.BroadcastProcessor;
import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for broadcasting notifications via Server-Sent Events.
 */
@ApplicationScoped
public class NotificationBroadcaster {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationBroadcaster.class);

    // Broadcast processor for all notifications
    private final BroadcastProcessor<Notification> allNotificationsProcessor = BroadcastProcessor.create();

    // Map of user ID to their personal notification processor
    private final Map<String, BroadcastProcessor<Notification>> userProcessors = new ConcurrentHashMap<>();

    /**
     * Broadcasts a notification to all subscribers.
     *
     * @param notification notification to broadcast
     */
    public void broadcastToAll(Notification notification) {
        LOGGER.info("Broadcasting notification to all: {}", notification);
        allNotificationsProcessor.onNext(notification);
    }

    /**
     * Sends a notification to a specific user.
     *
     * @param userId       user ID
     * @param notification notification to send
     */
    public void sendToUser(String userId, Notification notification) {
        LOGGER.info("Sending notification to user {}: {}", userId, notification);

        BroadcastProcessor<Notification> userProcessor = userProcessors.get(userId);
        if (userProcessor != null) {
            userProcessor.onNext(notification);
        } else {
            LOGGER.warn("No active subscription for user: {}", userId);
        }
    }

    /**
     * Gets the stream of all notifications.
     *
     * @return Multi stream of notifications
     */
    public Multi<Notification> getAllNotifications() {
        return allNotificationsProcessor;
    }

    /**
     * Gets the stream of notifications for a specific user.
     *
     * @param userId user ID
     * @return Multi stream of notifications
     */
    public Multi<Notification> getUserNotifications(String userId) {
        BroadcastProcessor<Notification> processor = userProcessors.computeIfAbsent(
                userId,
                k -> {
                    LOGGER.info("Creating notification processor for user: {}", userId);
                    return BroadcastProcessor.create();
                }
        );
        return processor;
    }

    /**
     * Unsubscribes a user from notifications.
     *
     * @param userId user ID
     */
    public void unsubscribeUser(String userId) {
        BroadcastProcessor<Notification> processor = userProcessors.remove(userId);
        if (processor != null) {
            processor.onComplete();
            LOGGER.info("User {} unsubscribed from notifications", userId);
        }
    }

    /**
     * Gets the count of active user subscriptions.
     *
     * @return subscription count
     */
    public int getActiveSubscriptions() {
        return userProcessors.size();
    }

    /**
     * Checks if a user has an active subscription.
     *
     * @param userId user ID
     * @return true if subscribed
     */
    public boolean isUserSubscribed(String userId) {
        return userProcessors.containsKey(userId);
    }
}
