package com.learning.resource;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * AdminResource provides admin-specific endpoints that require ADMIN role.
 * All endpoints in this resource require ADMIN role.
 */
@Path("/api/admin")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("ADMIN")
public class AdminResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminResource.class);

    @Inject
    SecurityIdentity securityIdentity;

    /**
     * Gets all users (admin only).
     * Requires ADMIN role.
     *
     * @return a Response with list of users
     */
    @GET
    @Path("/users")
    public Response getAllUsers() {
        String adminUser = securityIdentity.getPrincipal().getName();
        LOGGER.info("Admin {} requested all users", adminUser);

        return Response.ok("{" +
                "\"users\": [" +
                "  {\"username\": \"admin\", \"roles\": [\"ADMIN\", \"USER\"]}," +
                "  {\"username\": \"user\", \"roles\": [\"USER\"]}" +
                "]," +
                "\"requestedBy\": \"" + adminUser + "\"" +
                "}").build();
    }

    /**
     * Gets system statistics (admin only).
     * Requires ADMIN role.
     *
     * @return a Response with system statistics
     */
    @GET
    @Path("/stats")
    public Response getStats() {
        String adminUser = securityIdentity.getPrincipal().getName();
        LOGGER.info("Admin {} requested system statistics", adminUser);

        return Response.ok("{" +
                "\"totalUsers\": 2," +
                "\"totalRequests\": 1000," +
                "\"uptime\": \"24 hours\"," +
                "\"requestedBy\": \"" + adminUser + "\"" +
                "}").build();
    }

    /**
     * Gets audit logs (admin only).
     * Requires ADMIN role.
     *
     * @return a Response with audit logs
     */
    @GET
    @Path("/audit-logs")
    public Response getAuditLogs() {
        String adminUser = securityIdentity.getPrincipal().getName();
        LOGGER.info("Admin {} requested audit logs", adminUser);

        return Response.ok("{" +
                "\"logs\": [" +
                "  {\"timestamp\": \"2025-01-13T10:00:00\", \"action\": \"LOGIN\", \"user\": \"admin\"}," +
                "  {\"timestamp\": \"2025-01-13T10:05:00\", \"action\": \"LOGIN\", \"user\": \"user\"}," +
                "  {\"timestamp\": \"2025-01-13T10:10:00\", \"action\": \"ACCESS\", \"user\": \"user\", \"resource\": \"/api/user/profile\"}" +
                "]," +
                "\"requestedBy\": \"" + adminUser + "\"" +
                "}").build();
    }

    /**
     * Health check endpoint for admin service.
     *
     * @return a Response with health status
     */
    @GET
    @Path("/health")
    public Response health() {
        return Response.ok("{\"status\": \"UP\", \"service\": \"admin-service\"}").build();
    }
}