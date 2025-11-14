package com.learning.resource;

import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * UserResource provides user-specific endpoints that require authentication.
 * Requires USER role or higher.
 */
@Path("/api/user")
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
public class UserResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserResource.class);

    @Inject
    SecurityIdentity securityIdentity;

    /**
     * Gets the current user's profile.
     * Requires USER role.
     *
     * @return a Response with user profile information
     */
    @GET
    @Path("/profile")
    public Response getProfile() {
        String username = securityIdentity.getPrincipal().getName();
        LOGGER.info("User profile requested for: {}", username);

        return Response.ok("{" +
                "\"username\": \"" + username + "\"," +
                "\"roles\": " + securityIdentity.getRoles() + "," +
                "\"authenticated\": true" +
                "}").build();
    }

    /**
     * Gets the current user's roles.
     * Requires USER role.
     *
     * @return a Response with user roles
     */
    @GET
    @Path("/roles")
    public Response getRoles() {
        String username = securityIdentity.getPrincipal().getName();
        LOGGER.info("User roles requested for: {}", username);

        return Response.ok("{" +
                "\"username\": \"" + username + "\"," +
                "\"roles\": " + securityIdentity.getRoles() +
                "}").build();
    }

    /**
     * Health check endpoint for user service.
     *
     * @return a Response with health status
     */
    @GET
    @Path("/health")
    public Response health() {
        return Response.ok("{\"status\": \"UP\", \"service\": \"user-service\"}").build();
    }
}