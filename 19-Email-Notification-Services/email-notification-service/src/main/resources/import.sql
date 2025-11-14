-- Sample email notifications for testing
INSERT INTO email_notifications (id, recipient, subject, body, html_body, status, priority, created_at, updated_at, retry_count, max_retries)
VALUES 
(1, 'user1@example.com', 'Welcome to Our Platform', 'Welcome! Thank you for joining us.', false, 'SENT', 'NORMAL', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 3),
(2, 'user2@example.com', 'Password Reset Request', 'Your password reset code is: 123456', false, 'SENT', 'HIGH', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 3),
(3, 'user3@example.com', 'Order Confirmation', 'Your order #12345 has been confirmed.', true, 'PENDING', 'NORMAL', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 3);

-- Set sequence to continue from last ID
ALTER SEQUENCE email_notifications_seq RESTART WITH 4;