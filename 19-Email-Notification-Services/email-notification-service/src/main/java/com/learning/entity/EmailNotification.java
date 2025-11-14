package com.learning.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "email_notifications")
public class EmailNotification extends PanacheEntity {

    @NotBlank(message = "Recipient email is required")
    @Email(message = "Invalid email format")
    @Column(nullable = false)
    public String recipient;

    @Column(name = "cc_recipients")
    @ElementCollection
    @CollectionTable(name = "email_cc", joinColumns = @JoinColumn(name = "email_id"))
    @Column(name = "email")
    public List<String> ccRecipients = new ArrayList<>();

    @Column(name = "bcc_recipients")
    @ElementCollection
    @CollectionTable(name = "email_bcc", joinColumns = @JoinColumn(name = "email_id"))
    @Column(name = "email")
    public List<String> bccRecipients = new ArrayList<>();

    @NotBlank(message = "Subject is required")
    @Column(nullable = false)
    public String subject;

    @NotBlank(message = "Body is required")
    @Column(columnDefinition = "TEXT", nullable = false)
    public String body;

    @Column(name = "html_body")
    public Boolean htmlBody = false;

    @Column(name = "template_name")
    public String templateName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public EmailStatus status = EmailStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public EmailPriority priority = EmailPriority.NORMAL;

    @Column(name = "scheduled_at")
    public LocalDateTime scheduledAt;

    @Column(name = "sent_at")
    public LocalDateTime sentAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    public String errorMessage;

    @Column(name = "retry_count")
    public Integer retryCount = 0;

    @Column(name = "max_retries")
    public Integer maxRetries = 3;

    @Column(name = "created_at", nullable = false, updatable = false)
    public LocalDateTime createdAt;

    @Column(name = "updated_at")
    public LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Custom queries
    public static List<EmailNotification> findPending() {
        return list("status = ?1 and (scheduledAt is null or scheduledAt <= ?2)", 
                    EmailStatus.PENDING, LocalDateTime.now());
    }

    public static List<EmailNotification> findByStatus(EmailStatus status) {
        return list("status", status);
    }

    public static List<EmailNotification> findByRecipient(String recipient) {
        return list("recipient", recipient);
    }

    public static List<EmailNotification> findFailed() {
        return list("status = ?1 and retryCount < maxRetries", EmailStatus.FAILED);
    }

    public enum EmailStatus {
        PENDING,
        SENT,
        FAILED,
        CANCELLED
    }

    public enum EmailPriority {
        LOW,
        NORMAL,
        HIGH,
        URGENT
    }
}