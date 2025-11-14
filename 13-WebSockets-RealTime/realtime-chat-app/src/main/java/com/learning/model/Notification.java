package com.learning.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * Model representing a notification for SSE.
 */
public class Notification {

    private String id;
    private String title;
    private String message;
    private NotificationType type;
    private String userId;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    public enum NotificationType {
        INFO,
        SUCCESS,
        WARNING,
        ERROR,
        ALERT
    }

    public Notification() {
        this.timestamp = LocalDateTime.now();
        this.id = java.util.UUID.randomUUID().toString();
    }

    public Notification(String title, String message, NotificationType type, String userId) {
        this();
        this.title = title;
        this.message = message;
        this.type = type;
        this.userId = userId;
    }

    // Static factory methods
    public static Notification info(String title, String message, String userId) {
        return new Notification(title, message, NotificationType.INFO, userId);
    }

    public static Notification success(String title, String message, String userId) {
        return new Notification(title, message, NotificationType.SUCCESS, userId);
    }

    public static Notification warning(String title, String message, String userId) {
        return new Notification(title, message, NotificationType.WARNING, userId);
    }

    public static Notification error(String title, String message, String userId) {
        return new Notification(title, message, NotificationType.ERROR, userId);
    }

    public static Notification alert(String title, String message, String userId) {
        return new Notification(title, message, NotificationType.ALERT, userId);
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", message='" + message + '\'' +
                ", type=" + type +
                ", userId='" + userId + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
