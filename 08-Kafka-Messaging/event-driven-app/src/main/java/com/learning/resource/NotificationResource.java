package com.learning.resource;

import com.learning.model.NotificationEvent;
import com.learning.producer.NotificationProducer;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

/**
 * NotificationResource provides REST endpoints for notification management.
 * Notifications are published to Kafka for asynchronous processing.
 */
@Path("/api/notifications")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NotificationResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationResource.class);

    @Inject
    NotificationProducer notificationProducer;

    /**
     * Sends a notification and publishes it to Kafka.
     *
     * @param notificationEvent the notification event to send
     * @return a Uni containing the sent notification with HTTP 201
     */
    @POST
    @Path("/send")
    public Uni<Response> sendNotification(NotificationEvent notificationEvent) {
        LOGGER.info("Sending notification: {}", notificationEvent);

        // Generate notification ID if not provided
        if (notificationEvent.getNotificationId() == null || notificationEvent.getNotificationId().isEmpty()) {
            notificationEvent.setNotificationId(UUID.randomUUID().toString());
        }

        // Validate notification
        if (notificationEvent.getCustomerId() == null || notificationEvent.getCustomerId().isEmpty()) {
            LOGGER.error("Invalid notification: missing customer ID");
            return Uni.createFrom().item(
                    Response.status(Response.Status.BAD_REQUEST)
                            .entity("Customer ID is required")
                            .build()
            );
        }

        if (notificationEvent.getMessage() == null || notificationEvent.getMessage().isEmpty()) {
            LOGGER.error("Invalid notification: missing message");
            return Uni.createFrom().item(
                    Response.status(Response.Status.BAD_REQUEST)
                            .entity("Message is required")
                            .build()
            );
        }

        // Publish notification event
        return notificationProducer.publishAndReturn(notificationEvent)
                .map(publishedNotification -> Response.status(Response.Status.CREATED)
                        .entity(publishedNotification)
                        .build())
                .onFailure().recoverWithItem(throwable -> {
                    LOGGER.error("Failed to send notification", throwable);
                    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .entity("Failed to send notification: " + throwable.getMessage())
                            .build();
                });
    }

    /**
     * Gets notification status (simulated - in real app would query a database).
     *
     * @param notificationId the notification ID
     * @return a Uni containing the notification status
     */
    @GET
    @Path("/{notificationId}/status")
    public Uni<Response> getNotificationStatus(@PathParam("notificationId") String notificationId) {
        LOGGER.info("Getting status for notification: {}", notificationId);

        // In a real application, this would query a database
        // For now, return a simulated response
        NotificationEvent notification = new NotificationEvent();
        notification.setNotificationId(notificationId);
        notification.setStatus("SENT");

        return Uni.createFrom().item(
                Response.ok(notification).build()
        );
    }

    /**
     * Health check endpoint for notifications service.
     *
     * @return a Uni containing the health status
     */
    @GET
    @Path("/health")
    public Uni<Response> health() {
        return Uni.createFrom().item(
                Response.ok("{\"status\": \"UP\", \"service\": \"notification-service\"}").build()
        );
    }
}