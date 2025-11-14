package com.learning.service;

import com.learning.dto.EmailRequest;
import com.learning.entity.EmailNotification;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import io.quarkus.qute.Template;
import io.quarkus.qute.Location;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class EmailService {

    private static final Logger LOG = Logger.getLogger(EmailService.class);

    @Inject
    Mailer mailer;

    @Inject
    @Location("welcome")
    Template welcomeTemplate;

    @Inject
    @Location("password-reset")
    Template passwordResetTemplate;

    @Inject
    @Location("order-confirmation")
    Template orderConfirmationTemplate;

    /**
     * Send email immediately
     */
    @Transactional
    public EmailNotification sendEmail(EmailRequest request) {
        LOG.infof("Sending email to: %s", request.recipient);

        EmailNotification notification = createNotification(request);
        notification.persist();

        try {
            sendEmailNow(notification);
            notification.status = EmailNotification.EmailStatus.SENT;
            notification.sentAt = LocalDateTime.now();
            LOG.infof("Email sent successfully to: %s", request.recipient);
        } catch (Exception e) {
            LOG.errorf(e, "Failed to send email to: %s", request.recipient);
            notification.status = EmailNotification.EmailStatus.FAILED;
            notification.errorMessage = e.getMessage();
            notification.retryCount++;
        }

        return notification;
    }

    /**
     * Schedule email for later delivery
     */
    @Transactional
    public EmailNotification scheduleEmail(EmailRequest request) {
        LOG.infof("Scheduling email to: %s for: %s", request.recipient, request.scheduledAt);

        EmailNotification notification = createNotification(request);
        notification.scheduledAt = request.scheduledAt;
        notification.persist();

        return notification;
    }

    /**
     * Send email using template
     */
    @Transactional
    public EmailNotification sendTemplatedEmail(EmailRequest request) {
        LOG.infof("Sending templated email (%s) to: %s", request.templateName, request.recipient);

        // Render template
        String body = renderTemplate(request.templateName, request.templateData);
        request.body = body;
        request.htmlBody = true;

        return sendEmail(request);
    }

    /**
     * Send bulk emails
     */
    @Transactional
    public List<EmailNotification> sendBulkEmails(List<EmailRequest> requests) {
        LOG.infof("Sending bulk emails: %d recipients", requests.size());

        return requests.stream()
                .map(this::sendEmail)
                .toList();
    }

    /**
     * Retry failed emails
     */
    @Transactional
    public void retryFailedEmails() {
        List<EmailNotification> failedEmails = EmailNotification.findFailed();
        LOG.infof("Retrying %d failed emails", failedEmails.size());

        for (EmailNotification notification : failedEmails) {
            try {
                sendEmailNow(notification);
                notification.status = EmailNotification.EmailStatus.SENT;
                notification.sentAt = LocalDateTime.now();
                LOG.infof("Retry successful for email ID: %d", notification.id);
            } catch (Exception e) {
                LOG.errorf(e, "Retry failed for email ID: %d", notification.id);
                notification.retryCount++;
                notification.errorMessage = e.getMessage();
            }
        }
    }

    /**
     * Process scheduled emails (runs every minute)
     */
    @Scheduled(every = "60s")
    @Transactional
    public void processScheduledEmails() {
        List<EmailNotification> pendingEmails = EmailNotification.findPending();

        if (!pendingEmails.isEmpty()) {
            LOG.infof("Processing %d scheduled emails", pendingEmails.size());

            for (EmailNotification notification : pendingEmails) {
                try {
                    sendEmailNow(notification);
                    notification.status = EmailNotification.EmailStatus.SENT;
                    notification.sentAt = LocalDateTime.now();
                } catch (Exception e) {
                    LOG.errorf(e, "Failed to send scheduled email ID: %d", notification.id);
                    notification.status = EmailNotification.EmailStatus.FAILED;
                    notification.errorMessage = e.getMessage();
                    notification.retryCount++;
                }
            }
        }
    }

    /**
     * Cancel scheduled email
     */
    @Transactional
    public boolean cancelEmail(Long id) {
        EmailNotification notification = EmailNotification.findById(id);
        if (notification != null && notification.status == EmailNotification.EmailStatus.PENDING) {
            notification.status = EmailNotification.EmailStatus.CANCELLED;
            LOG.infof("Email ID %d cancelled", id);
            return true;
        }
        return false;
    }

    /**
     * Get email status
     */
    public EmailNotification getEmailStatus(Long id) {
        return EmailNotification.findById(id);
    }

    /**
     * Get emails by recipient
     */
    public List<EmailNotification> getEmailsByRecipient(String recipient) {
        return EmailNotification.findByRecipient(recipient);
    }

    /**
     * Get emails by status
     */
    public List<EmailNotification> getEmailsByStatus(EmailNotification.EmailStatus status) {
        return EmailNotification.findByStatus(status);
    }

    // Private helper methods

    private EmailNotification createNotification(EmailRequest request) {
        EmailNotification notification = new EmailNotification();
        notification.recipient = request.recipient;
        notification.ccRecipients = request.ccRecipients;
        notification.bccRecipients = request.bccRecipients;
        notification.subject = request.subject;
        notification.body = request.body;
        notification.htmlBody = request.htmlBody;
        notification.templateName = request.templateName;
        notification.priority = request.priority;
        notification.scheduledAt = request.scheduledAt;
        return notification;
    }

    private void sendEmailNow(EmailNotification notification) {
        Mail mail = Mail.withHtml(
                notification.recipient,
                notification.subject,
                notification.htmlBody ? notification.body : "<pre>" + notification.body + "</pre>"
        );

        // Add CC recipients
        if (notification.ccRecipients != null && !notification.ccRecipients.isEmpty()) {
            mail.setCc(notification.ccRecipients);
        }

        // Add BCC recipients
        if (notification.bccRecipients != null && !notification.bccRecipients.isEmpty()) {
            mail.setBcc(notification.bccRecipients);
        }

        mailer.send(mail);
    }

    private String renderTemplate(String templateName, Object data) {
        return switch (templateName) {
            case "welcome" -> welcomeTemplate.data(data).render();
            case "password-reset" -> passwordResetTemplate.data(data).render();
            case "order-confirmation" -> orderConfirmationTemplate.data(data).render();
            default -> throw new IllegalArgumentException("Unknown template: " + templateName);
        };
    }
}