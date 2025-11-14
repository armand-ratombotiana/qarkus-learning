package com.learning.dto;

import com.learning.entity.EmailNotification;

import java.time.LocalDateTime;

public class EmailResponse {

    public Long id;
    public String recipient;
    public String subject;
    public EmailNotification.EmailStatus status;
    public EmailNotification.EmailPriority priority;
    public LocalDateTime scheduledAt;
    public LocalDateTime sentAt;
    public LocalDateTime createdAt;
    public String message;

    public EmailResponse() {
    }

    public EmailResponse(EmailNotification notification, String message) {
        this.id = notification.id;
        this.recipient = notification.recipient;
        this.subject = notification.subject;
        this.status = notification.status;
        this.priority = notification.priority;
        this.scheduledAt = notification.scheduledAt;
        this.sentAt = notification.sentAt;
        this.createdAt = notification.createdAt;
        this.message = message;
    }

    public static EmailResponse from(EmailNotification notification) {
        return new EmailResponse(notification, "Email processed successfully");
    }
}