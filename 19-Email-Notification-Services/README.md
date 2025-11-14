# Module 19: Email & Notification Services

## 📧 Overview

This module demonstrates how to build a comprehensive **Email & Notification Service** using Quarkus. Learn how to send emails, use templates, schedule notifications, handle retries, and manage email delivery status.

## 🎯 Learning Objectives

- Configure and use Quarkus Mailer
- Create HTML email templates with Qute
- Implement email scheduling and retry logic
- Build a notification management system
- Handle bulk email operations
- Track email delivery status
- Integrate with SMTP servers

## 🏗️ Architecture

```
┌─────────────────┐
│  Email Resource │ ← REST API
└────────┬────────┘
         │
┌────────▼────────┐
│  Email Service  │ ← Business Logic
└────────┬────────┘
         │
    ┌────┴────┐
    │         │
┌───▼──┐  ┌──▼────┐
│Mailer│  │Database│
└──────┘  └────────┘
```

## 📦 Features Implemented

### 1. **Email Sending**
- ✅ Send plain text emails
- ✅ Send HTML emails
- ✅ CC and BCC support
- ✅ Email validation
- ✅ Priority levels (LOW, NORMAL, HIGH, URGENT)

### 2. **Email Templates**
- ✅ Welcome email template
- ✅ Password reset template
- ✅ Order confirmation template
- ✅ Qute template engine integration
- ✅ Dynamic data binding

### 3. **Scheduling & Automation**
- ✅ Schedule emails for future delivery
- ✅ Automatic processing of scheduled emails
- ✅ Retry failed emails automatically
- ✅ Configurable retry limits

### 4. **Notification Management**
- ✅ Track email status (PENDING, SENT, FAILED, CANCELLED)
- ✅ Email history and audit trail
- ✅ Query emails by recipient or status
- ✅ Cancel scheduled emails

### 5. **Bulk Operations**
- ✅ Send bulk emails
- ✅ Batch processing
- ✅ Performance optimization

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL (or use DevServices)
- SMTP server (or use MailHog for testing)

### Setup MailHog (Local SMTP Server)

```bash
# Using Docker
docker run -d -p 1025:1025 -p 8025:8025 mailhog/mailhog

# Access web UI at: http://localhost:8025
```

### Run the Application

```bash
cd 19-Email-Notification-Services/email-notification-service

# Development mode
mvn quarkus:dev

# The application will start on http://localhost:8080
```

## 📡 API Endpoints

### Send Email
```bash
POST /api/emails/send
Content-Type: application/json

{
  "recipient": "user@example.com",
  "subject": "Test Email",
  "body": "This is a test email",
  "htmlBody": false,
  "priority": "NORMAL"
}
```

### Send Templated Email
```bash
POST /api/emails/send-template
Content-Type: application/json

{
  "recipient": "user@example.com",
  "subject": "Welcome!",
  "templateName": "welcome",
  "templateData": {
    "name": "John Doe",
    "email": "john@example.com",
    "activationLink": "https://example.com/activate/123"
  }
}
```

### Schedule Email
```bash
POST /api/emails/schedule
Content-Type: application/json

{
  "recipient": "user@example.com",
  "subject": "Scheduled Email",
  "body": "This email will be sent later",
  "scheduledAt": "2025-12-31T10:00:00"
}
```

### Send Bulk Emails
```bash
POST /api/emails/bulk
Content-Type: application/json

[
  {
    "recipient": "user1@example.com",
    "subject": "Bulk Email 1",
    "body": "Message 1"
  },
  {
    "recipient": "user2@example.com",
    "subject": "Bulk Email 2",
    "body": "Message 2"
  }
]
```

### Get Email Status
```bash
GET /api/emails/{id}
```

### Get Emails by Recipient
```bash
GET /api/emails/recipient/user@example.com
```

### Get Emails by Status
```bash
GET /api/emails/status/SENT
```

### Cancel Scheduled Email
```bash
DELETE /api/emails/{id}/cancel
```

### Retry Failed Emails
```bash
POST /api/emails/retry-failed
```

### Get All Emails
```bash
GET /api/emails
```

## 🎨 Email Templates

### Available Templates

1. **welcome.html** - User welcome email
2. **password-reset.html** - Password reset email
3. **order-confirmation.html** - Order confirmation email

### Template Variables

#### Welcome Template
```json
{
  "name": "User Name",
  "email": "user@example.com",
  "activationLink": "https://example.com/activate/token"
}
```

#### Password Reset Template
```json
{
  "name": "User Name",
  "resetCode": "123456",
  "resetLink": "https://example.com/reset/token"
}
```

#### Order Confirmation Template
```json
{
  "customerName": "John Doe",
  "orderNumber": "12345",
  "orderDate": "2025-11-13",
  "deliveryDate": "2025-11-20",
  "items": [
    {"name": "Product 1", "quantity": 2, "price": "29.99"},
    {"name": "Product 2", "quantity": 1, "price": "49.99"}
  ],
  "total": "109.97",
  "trackingLink": "https://example.com/track/12345"
}
```

## ⚙️ Configuration

### SMTP Configuration (application.properties)

```properties
# Local Development (MailHog)
quarkus.mailer.from=noreply@learning.com
quarkus.mailer.host=localhost
quarkus.mailer.port=1025
quarkus.mailer.start-tls=DISABLED

# Gmail Configuration (Production)
quarkus.mailer.host=smtp.gmail.com
quarkus.mailer.port=587
quarkus.mailer.start-tls=REQUIRED
quarkus.mailer.username=your-email@gmail.com
quarkus.mailer.password=your-app-password
```

### Database Configuration

```properties
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=postgres
quarkus.datasource.password=postgres
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/emaildb
```

## 🧪 Testing

### Run Tests
```bash
mvn test
```

### Manual Testing with cURL

```bash
# Send simple email
curl -X POST http://localhost:8080/api/emails/send \
  -H "Content-Type: application/json" \
  -d '{
    "recipient": "test@example.com",
    "subject": "Test Email",
    "body": "Hello from Quarkus!"
  }'

# Send welcome email
curl -X POST http://localhost:8080/api/emails/send-template \
  -H "Content-Type: application/json" \
  -d '{
    "recipient": "newuser@example.com",
    "subject": "Welcome!",
    "templateName": "welcome",
    "templateData": {
      "name": "John Doe",
      "email": "john@example.com",
      "activationLink": "https://example.com/activate/abc123"
    }
  }'
```

## 📊 Database Schema

```sql
CREATE TABLE email_notifications (
    id BIGSERIAL PRIMARY KEY,
    recipient VARCHAR(255) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    body TEXT NOT NULL,
    html_body BOOLEAN DEFAULT FALSE,
    template_name VARCHAR(100),
    status VARCHAR(20) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    scheduled_at TIMESTAMP,
    sent_at TIMESTAMP,
    error_message TEXT,
    retry_count INTEGER DEFAULT 0,
    max_retries INTEGER DEFAULT 3,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

## 🔄 Scheduled Jobs

### Email Processor
- **Frequency**: Every 60 seconds
- **Function**: Processes pending scheduled emails
- **Retry Logic**: Automatically retries failed emails up to max_retries

## 🎓 Key Concepts

### 1. Quarkus Mailer
- Reactive and imperative APIs
- Template integration
- SMTP configuration
- Mock mode for testing

### 2. Qute Templates
- Type-safe templating
- HTML email support
- Dynamic data binding
- Template inheritance

### 3. Email Scheduling
- Database-backed scheduling
- Automatic processing
- Retry mechanism
- Status tracking

### 4. Error Handling
- Graceful failure handling
- Retry logic
- Error logging
- Status updates

## 🛠️ Production Considerations

### 1. SMTP Configuration
- Use authenticated SMTP servers
- Enable TLS/SSL
- Configure rate limits
- Monitor delivery rates

### 2. Performance
- Implement connection pooling
- Use async sending for bulk emails
- Add queue management
- Monitor memory usage

### 3. Security
- Validate email addresses
- Sanitize email content
- Implement rate limiting
- Use secure credentials

### 4. Monitoring
- Track delivery rates
- Monitor failed emails
- Set up alerts
- Log important events

## 📚 Additional Resources

- [Quarkus Mailer Guide](https://quarkus.io/guides/mailer)
- [Qute Template Engine](https://quarkus.io/guides/qute)
- [Email Best Practices](https://www.emailonacid.com/blog/article/email-development/email-development-best-practices/)
- [SMTP Configuration](https://www.smtp.com/smtp-configuration/)

## 🎯 Next Steps

1. Add attachment support
2. Implement email templates editor
3. Add email analytics
4. Integrate with notification preferences
5. Add SMS notifications
6. Implement webhook notifications

## 📝 Summary

This module provides a complete email notification system with:
- ✅ Multiple sending methods
- ✅ Template support
- ✅ Scheduling capabilities
- ✅ Retry logic
- ✅ Status tracking
- ✅ Production-ready features

Perfect for building notification systems, transactional emails, and marketing campaigns!