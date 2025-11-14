package com.learning.service;

import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * NotificationService handles sending notifications to users.
 */
@ApplicationScoped
public class NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationService.class);

    /**
     * Sends an email notification.
     *
     * @param email the recipient email
     * @param subject the email subject
     * @param body the email body
     * @return true if sent successfully
     */
    public boolean sendEmail(String email, String subject, String body) {
        LOGGER.info("Sending email to: {}", email);

        // Validate email
        if (!isValidEmail(email)) {
            LOGGER.error("Invalid email address: {}", email);
            return false;
        }

        // Validate subject and body
        if (subject == null || subject.isEmpty()) {
            LOGGER.error("Email subject is required");
            return false;
        }

        if (body == null || body.isEmpty()) {
            LOGGER.error("Email body is required");
            return false;
        }

        try {
            simulateEmailSending(email, subject, body);
            LOGGER.info("Email sent successfully to: {}", email);
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to send email to: {}", email, e);
            return false;
        }
    }

    /**
     * Sends an SMS notification.
     *
     * @param phoneNumber the recipient phone number
     * @param message the SMS message
     * @return true if sent successfully
     */
    public boolean sendSMS(String phoneNumber, String message) {
        LOGGER.info("Sending SMS to: {}", phoneNumber);

        // Validate phone number
        if (!isValidPhoneNumber(phoneNumber)) {
            LOGGER.error("Invalid phone number: {}", phoneNumber);
            return false;
        }

        // Validate message
        if (message == null || message.isEmpty()) {
            LOGGER.error("SMS message is required");
            return false;
        }

        // SMS message length limit (typically 160 characters)
        if (message.length() > 160) {
            LOGGER.error("SMS message exceeds 160 characters");
            return false;
        }

        try {
            simulateSMSSending(phoneNumber, message);
            LOGGER.info("SMS sent successfully to: {}", phoneNumber);
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to send SMS to: {}", phoneNumber, e);
            return false;
        }
    }

    /**
     * Validates an email address.
     *
     * @param email the email to validate
     * @return true if valid
     */
    public boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }

        // Simple email validation regex
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailRegex);
    }

    /**
     * Validates a phone number.
     *
     * @param phoneNumber the phone number to validate
     * @return true if valid
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return false;
        }

        // Remove common formatting characters
        String cleanNumber = phoneNumber.replaceAll("[\\s()-]", "");

        // Check if it's all digits
        if (!cleanNumber.matches("\\d+")) {
            return false;
        }

        // Check length (typically 10-15 digits)
        return cleanNumber.length() >= 10 && cleanNumber.length() <= 15;
    }

    /**
     * Simulates email sending.
     *
     * @param email the recipient email
     * @param subject the subject
     * @param body the body
     * @throws Exception if sending fails
     */
    private void simulateEmailSending(String email, String subject, String body) throws Exception {
        // Simulate network delay
        Thread.sleep(50);

        LOGGER.debug("Email Details:");
        LOGGER.debug("  To: {}", email);
        LOGGER.debug("  Subject: {}", subject);
        LOGGER.debug("  Body: {}", body);
    }

    /**
     * Simulates SMS sending.
     *
     * @param phoneNumber the recipient phone number
     * @param message the message
     * @throws Exception if sending fails
     */
    private void simulateSMSSending(String phoneNumber, String message) throws Exception {
        // Simulate network delay
        Thread.sleep(50);

        LOGGER.debug("SMS Details:");
        LOGGER.debug("  To: {}", phoneNumber);
        LOGGER.debug("  Message: {}", message);
    }

    /**
     * Sends a notification to multiple recipients.
     *
     * @param recipients the list of email recipients
     * @param subject the email subject
     * @param body the email body
     * @return the number of successful sends
     */
    public int sendBulkEmail(java.util.List<String> recipients, String subject, String body) {
        LOGGER.info("Sending bulk email to {} recipients", recipients.size());

        int successCount = 0;
        for (String email : recipients) {
            if (sendEmail(email, subject, body)) {
                successCount++;
            }
        }

        LOGGER.info("Bulk email sent: {} successful out of {}", successCount, recipients.size());
        return successCount;
    }
}