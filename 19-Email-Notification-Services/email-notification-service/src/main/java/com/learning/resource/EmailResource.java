package com.learning.resource;

import com.learning.dto.EmailRequest;
import com.learning.dto.EmailResponse;
import com.learning.entity.EmailNotification;
import com.learning.service.EmailService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.List;

@Path("/api/emails")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EmailResource {

    private static final Logger LOG = Logger.getLogger(EmailResource.class);

    @Inject
    EmailService emailService;

    @POST
    @Path("/send")
    public Response sendEmail(@Valid EmailRequest request) {
        LOG.infof("Received request to send email to: %s", request.recipient);
        EmailNotification notification = emailService.sendEmail(request);
        return Response.ok(EmailResponse.from(notification)).build();
    }

    @POST
    @Path("/schedule")
    public Response scheduleEmail(@Valid EmailRequest request) {
        if (request.scheduledAt == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("scheduledAt is required for scheduled emails")
                    .build();
        }
        LOG.infof("Received request to schedule email to: %s", request.recipient);
        EmailNotification notification = emailService.scheduleEmail(request);
        return Response.ok(EmailResponse.from(notification)).build();
    }

    @POST
    @Path("/send-template")
    public Response sendTemplatedEmail(@Valid EmailRequest request) {
        if (request.templateName == null || request.templateName.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("templateName is required")
                    .build();
        }
        LOG.infof("Received request to send templated email to: %s", request.recipient);
        EmailNotification notification = emailService.sendTemplatedEmail(request);
        return Response.ok(EmailResponse.from(notification)).build();
    }

    @POST
    @Path("/bulk")
    public Response sendBulkEmails(List<@Valid EmailRequest> requests) {
        LOG.infof("Received request to send bulk emails: %d recipients", requests.size());
        List<EmailNotification> notifications = emailService.sendBulkEmails(requests);
        List<EmailResponse> responses = notifications.stream()
                .map(EmailResponse::from)
                .toList();
        return Response.ok(responses).build();
    }

    @POST
    @Path("/retry-failed")
    public Response retryFailedEmails() {
        LOG.info("Received request to retry failed emails");
        emailService.retryFailedEmails();
        return Response.ok().entity("Failed emails retry initiated").build();
    }

    @DELETE
    @Path("/{id}/cancel")
    public Response cancelEmail(@PathParam("id") Long id) {
        LOG.infof("Received request to cancel email ID: %d", id);
        boolean cancelled = emailService.cancelEmail(id);
        if (cancelled) {
            return Response.ok().entity("Email cancelled successfully").build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                .entity("Email not found or cannot be cancelled")
                .build();
    }

    @GET
    @Path("/{id}")
    public Response getEmailStatus(@PathParam("id") Long id) {
        EmailNotification notification = emailService.getEmailStatus(id);
        if (notification == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Email not found")
                    .build();
        }
        return Response.ok(notification).build();
    }

    @GET
    @Path("/recipient/{email}")
    public Response getEmailsByRecipient(@PathParam("email") String email) {
        List<EmailNotification> notifications = emailService.getEmailsByRecipient(email);
        return Response.ok(notifications).build();
    }

    @GET
    @Path("/status/{status}")
    public Response getEmailsByStatus(@PathParam("status") EmailNotification.EmailStatus status) {
        List<EmailNotification> notifications = emailService.getEmailsByStatus(status);
        return Response.ok(notifications).build();
    }

    @GET
    public Response getAllEmails() {
        List<EmailNotification> notifications = EmailNotification.listAll();
        return Response.ok(notifications).build();
    }
}