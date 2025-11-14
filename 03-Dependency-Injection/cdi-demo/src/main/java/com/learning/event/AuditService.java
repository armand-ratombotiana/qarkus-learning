package com.learning.event;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.jboss.logging.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Service that audits user events
 */
@ApplicationScoped
public class AuditService {

    private static final Logger LOG = Logger.getLogger(AuditService.class);

    private final List<String> auditLog = new ArrayList<>();

    /**
     * Observes UserCreatedEvent and logs audit entry
     */
    public void onUserCreated(@Observes UserCreatedEvent event) {
        String entry = "User created: " + event.getUser().getUsername() +
                       " at " + event.getUser().getCreatedAt();
        LOG.infof("📝 Audit: %s", entry);
        auditLog.add(entry);
    }

    public List<String> getAuditLog() {
        return new ArrayList<>(auditLog);
    }
}
