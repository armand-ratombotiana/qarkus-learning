package com.learning;

import com.learning.event.AuditService;
import com.learning.event.EmailService;
import com.learning.service.UserService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class EventTest {

    @Inject
    UserService userService;

    @Inject
    EmailService emailService;

    @Inject
    AuditService auditService;

    @Test
    public void testUserCreatedEventFiresEmailAndAudit() {
        int initialEmails = emailService.getEmailsSent();
        int initialAudits = auditService.getAuditLog().size();

        // Create user - should fire event
        User user = new User();
        user.setUsername("eventtest");
        user.setEmail("event@test.com");
        user.setRole("USER");

        userService.createUser(user);

        // Verify email was sent
        assertEquals(initialEmails + 1, emailService.getEmailsSent());

        // Verify audit was logged
        assertEquals(initialAudits + 1, auditService.getAuditLog().size());
        assertTrue(auditService.getAuditLog().get(initialAudits).contains("eventtest"));
    }
}
