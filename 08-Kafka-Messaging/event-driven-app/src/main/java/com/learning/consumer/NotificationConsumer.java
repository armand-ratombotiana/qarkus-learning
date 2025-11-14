package com.learning.consumer;

import com.learning.model.NotificationEvent;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * NotificationConsumer consumes notification events from Kafka and processes them.
 * It listens to the 'notifications-in' channel and sends notifications to customers.
 */
@ApplicationScoped
public class NotificationConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationConsumer.class);

    /**
     * Consumes notification events from Kafka and sends them to customers.
     * In a real application, this would integrate with an email/SMS service.
     *
     * @param notificationEvent the notification event to process
     * @return a Uni that completes when the notification is sent
     */
    @Incoming("notifications-in")
    public Uni<Void> sendNotification(NotificationEvent notificationEvent) {
        LOGGER.info("Received notification event: {}", notificationEvent);

        // Validate notification
        if (notificationEvent.getNotificationId() == null || 
            notificationEvent.getNotificationId().isEmpty()) {
            LOGGER.error("Invalid notification event: missing notification ID");
            return Uni.createFrom().voidItem();
        }

        // Simulate sending notification (in real app, call email/SMS service)
        return Uni.createFrom().item(() -> {
            LOGGER.info("Sending {} notification to {}", 
                    notificationEvent.getNotificationType(), 
                    notificationEvent.getCustomerEmail());
            
            // Simulate email sending
            simulateSendEmail(notificationEvent);
            
            notificationEvent.setStatus("SENT");
            LOGGER.info("Notification sent successfully: {}", notificationEvent.getNotificationId());
            
            return null;
        });
    }

    /**
     * Simulates sending an email notification.
     * In a real application, this would call an email service like SendGrid, AWS SES, etc.
     *
     * @param notificationEvent the notification event containing email details
     */
    private void simulateSendEmail(NotificationEvent notificationEvent) {
        // Simulate email sending delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.error("Email sending interrupted", e);
        }

        // Log email details
        LOGGER.debug("Email Details:");
        LOGGER.debug("  To: {}", notificationEvent.getCustomerEmail());
        LOGGER.debug("  Subject: Order Notification - {}", notificationEvent.getOrderId());
        LOGGER.debug("  Body: {}", notificationEvent.getMessage());
        LOGGER.debug("  Type: {}", notificationEvent.getNotificationType());
    }
}