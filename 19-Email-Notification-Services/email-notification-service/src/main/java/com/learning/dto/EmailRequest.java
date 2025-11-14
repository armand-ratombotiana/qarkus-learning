package com.learning.dto;

import com.learning.entity.EmailNotification;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmailRequest {

    @NotBlank(message = "Recipient email is required")
    @Email(message = "Invalid email format")
    public String recipient;

    public List<String> ccRecipients = new ArrayList<>();
    public List<String> bccRecipients = new ArrayList<>();

    @NotBlank(message = "Subject is required")
    public String subject;

    public String body;
    public Boolean htmlBody = false;
    public String templateName;
    public Map<String, Object> templateData = new HashMap<>();
    public EmailNotification.EmailPriority priority = EmailNotification.EmailPriority.NORMAL;
    public LocalDateTime scheduledAt;

    // Getters and Setters
    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public List<String> getCcRecipients() {
        return ccRecipients;
    }

    public void setCcRecipients(List<String> ccRecipients) {
        this.ccRecipients = ccRecipients;
    }

    public List<String> getBccRecipients() {
        return bccRecipients;
    }

    public void setBccRecipients(List<String> bccRecipients) {
        this.bccRecipients = bccRecipients;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public Boolean getHtmlBody() {
        return htmlBody;
    }

    public void setHtmlBody(Boolean htmlBody) {
        this.htmlBody = htmlBody;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public Map<String, Object> getTemplateData() {
        return templateData;
    }

    public void setTemplateData(Map<String, Object> templateData) {
        this.templateData = templateData;
    }

    public EmailNotification.EmailPriority getPriority() {
        return priority;
    }

    public void setPriority(EmailNotification.EmailPriority priority) {
        this.priority = priority;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }
}