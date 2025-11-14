package com.learning.event;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.jboss.logging.Logger;

/**
 * Service that observes user events
 */
@ApplicationScoped
public class EmailService {

    private static final Logger LOG = Logger.getLogger(EmailService.class);

    private int emailsSent = 0;

    /**
     * Observes UserCreatedEvent and sends welcome email
     */
    public void onUserCreated(@Observes UserCreatedEvent event) {
        LOG.infof("📧 Sending welcome email to: %s", event.getUser().getEmail());
        // Simulate email sending
        emailsSent++;
        LOG.infof("Welcome email sent to %s", event.getUser().getUsername());
    }

    public int getEmailsSent() {
        return emailsSent;
    }
}
