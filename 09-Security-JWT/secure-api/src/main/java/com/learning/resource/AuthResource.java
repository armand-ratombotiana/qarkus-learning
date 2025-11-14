package com.learning.resource;

import com.learning.model.LoginRequest;
import com.learning.model.TokenResponse;
import com.learning.service.TokenService;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

/**
 * AuthResource provides authentication endpoints for login and token generation.
 */
@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthResource.class);

    @Inject
    TokenService tokenService;

    @Inject
    SecurityIdentity securityIdentity;

    /**
     * Authenticates a user and returns a JWT token.
     * In a real application, this would validate credentials against a database.
     *
     * @param loginRequest the login credentials
     * @return a TokenResponse with the JWT token
     */
    @POST
    @Path("/login")
    public Response login(LoginRequest loginRequest) {
        LOGGER.info("Login attempt for user: {}", loginRequest.getUsername());

        // Validate input
        if (loginRequest.getUsername() == null || loginRequest.getUsername().isEmpty()) {
            LOGGER.error("Login failed: username is required");
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Username is required\"}")
                    .build();
        }

        if (loginRequest.getPassword() == null || loginRequest.getPassword().isEmpty()) {
            LOGGER.error("Login failed: password is required");
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Password is required\"}")
                    .build();
        }

        // Validate credentials (in real app, check against database)
        if (!isValidCredentials(loginRequest.getUsername(), loginRequest.getPassword())) {
            LOGGER.error("Login failed: invalid credentials for user: {}", loginRequest.getUsername());
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\": \"Invalid username or password\"}")
                    .build();
        }

        try {
            // Get user roles (in real app, fetch from database)
            Set<String> roles = getUserRoles(loginRequest.getUsername());

            // Generate JWT token
            String token = tokenService.generateToken(loginRequest.getUsername(), roles);

            // Create response
            TokenResponse tokenResponse = new TokenResponse(
                    token,
                    "Bearer",
                    tokenService.getTokenExpirationSeconds(),
                    loginRequest.getUsername()
            );

            LOGGER.info("Login successful for user: {}", loginRequest.getUsername());
            return Response.ok(tokenResponse).build();
        } catch (Exception e) {
            LOGGER.error("Login failed for user: {}", loginRequest.getUsername(), e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to generate token\"}")
                    .build();
        }
    }

    /**
     * Validates user credentials.
     * In a real application, this would check against a database with hashed passwords.
     *
     * @param username the username
     * @param password the password
     * @return true if credentials are valid
     */
    private boolean isValidCredentials(String username, String password) {
        // Demo credentials - in production, use a database
        return (username.equals("admin") && password.equals("admin")) ||
               (username.equals("user") && password.equals("user"));
    }

    /**
     * Gets user roles.
     * In a real application, this would fetch from a database.
     *
     * @param username the username
     * @return the set of user roles
     */
    private Set<String> getUserRoles(String username) {
        Set<String> roles = new HashSet<>();
        if ("admin".equals(username)) {
            roles.add("ADMIN");
            roles.add("USER");
        } else {
            roles.add("USER");
        }
        return roles;
    }

    /**
     * Health check endpoint for auth service.
     *
     * @return a Response with health status
     */
    @GET
    @Path("/health")
    public Response health() {
        return Response.ok("{\"status\": \"UP\", \"service\": \"auth-service\"}").build();
    }
}