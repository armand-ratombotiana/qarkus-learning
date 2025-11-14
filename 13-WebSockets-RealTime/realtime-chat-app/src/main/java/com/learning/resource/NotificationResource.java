package com.learning.resource;

import com.learning.model.Notification;
import com.learning.sse.NotificationBroadcaster;
import io.smallrye.mutiny.Multi;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.RestStreamElementType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Map;

/**
 * REST resource for Server-Sent Events notifications.
 */
@Path("/api/notifications")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NotificationResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationResource.class);

    @Inject
    NotificationBroadcaster broadcaster;

    /**
     * SSE endpoint for all notifications.
     *
     * @return Multi stream of notifications
     */
    @GET
    @Path("/stream/all")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @RestStreamElementType(MediaType.APPLICATION_JSON)
    public Multi<Notification> streamAllNotifications() {
        LOGGER.info("Client subscribed to all notifications stream");

        return broadcaster.getAllNotifications()
                .onCancellation().invoke(() -> LOGGER.info("Client unsubscribed from all notifications"));
    }

    /**
     * SSE endpoint for user-specific notifications.
     *
     * @param userId user ID
     * @return Multi stream of notifications
     */
    @GET
    @Path("/stream/user/{userId}")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @RestStreamElementType(MediaType.APPLICATION_JSON)
    public Multi<Notification> streamUserNotifications(@PathParam("userId") String userId) {
        LOGGER.info("User {} subscribed to notifications stream", userId);

        return broadcaster.getUserNotifications(userId)
                .onCancellation().invoke(() -> {
                    LOGGER.info("User {} unsubscribed from notifications", userId);
                    broadcaster.unsubscribeUser(userId);
                });
    }

    /**
     * SSE endpoint with heartbeat to keep connection alive.
     *
     * @param userId user ID
     * @return Multi stream of notifications with heartbeats
     */
    @GET
    @Path("/stream/user/{userId}/keepalive")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @RestStreamElementType(MediaType.APPLICATION_JSON)
    public Multi<Notification> streamWithHeartbeat(@PathParam("userId") String userId) {
        LOGGER.info("User {} subscribed to notifications stream with heartbeat", userId);

        // Create a heartbeat notification every 30 seconds
        Multi<Notification> heartbeat = Multi.createFrom().ticks().every(Duration.ofSeconds(30))
                .map(tick -> Notification.info("Heartbeat", "Connection alive", userId));

        // Merge user notifications with heartbeat
        return Multi.createBy().merging()
                .streams(broadcaster.getUserNotifications(userId), heartbeat)
                .onCancellation().invoke(() -> {
                    LOGGER.info("User {} unsubscribed from notifications (keepalive)", userId);
                    broadcaster.unsubscribeUser(userId);
                });
    }

    /**
     * Sends a notification to all subscribers.
     *
     * @param request notification data
     * @return response
     */
    @POST
    @Path("/broadcast")
    public Response broadcastNotification(Map<String, String> request) {
        String title = request.getOrDefault("title", "Notification");
        String message = request.getOrDefault("message", "");
        String typeStr = request.getOrDefault("type", "INFO");

        try {
            Notification.NotificationType type = Notification.NotificationType.valueOf(typeStr.toUpperCase());
            Notification notification = new Notification(title, message, type, "all");

            broadcaster.broadcastToAll(notification);

            LOGGER.info("Broadcasted notification: {}", notification);

            return Response.ok(Map.of(
                    "status", "success",
                    "message", "Notification broadcasted",
                    "notificationId", notification.getId()
            )).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Invalid notification type: " + typeStr))
                    .build();
        }
    }

    /**
     * Sends a notification to a specific user.
     *
     * @param userId  user ID
     * @param request notification data
     * @return response
     */
    @POST
    @Path("/send/{userId}")
    public Response sendToUser(@PathParam("userId") String userId, Map<String, String> request) {
        String title = request.getOrDefault("title", "Notification");
        String message = request.getOrDefault("message", "");
        String typeStr = request.getOrDefault("type", "INFO");

        try {
            Notification.NotificationType type = Notification.NotificationType.valueOf(typeStr.toUpperCase());
            Notification notification = new Notification(title, message, type, userId);

            broadcaster.sendToUser(userId, notification);

            LOGGER.info("Sent notification to user {}: {}", userId, notification);

            return Response.ok(Map.of(
                    "status", "success",
                    "message", "Notification sent to user " + userId,
                    "notificationId", notification.getId()
            )).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Invalid notification type: " + typeStr))
                    .build();
        }
    }

    /**
     * Gets active subscriptions count.
     *
     * @return subscription statistics
     */
    @GET
    @Path("/stats")
    public Response getStats() {
        return Response.ok(Map.of(
                "activeSubscriptions", broadcaster.getActiveSubscriptions()
        )).build();
    }

    /**
     * Checks if a user is subscribed.
     *
     * @param userId user ID
     * @return subscription status
     */
    @GET
    @Path("/subscription/{userId}")
    public Response checkSubscription(@PathParam("userId") String userId) {
        boolean subscribed = broadcaster.isUserSubscribed(userId);

        return Response.ok(Map.of(
                "userId", userId,
                "subscribed", subscribed
        )).build();
    }
}
