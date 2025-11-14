package com.learning.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * REST endpoint demonstrating logging capabilities
 */
@Path("/api/logging")
@Produces(MediaType.APPLICATION_JSON)
public class LoggingResource {

    private static final Logger LOG = Logger.getLogger(LoggingResource.class);

    /**
     * Demonstrates all log levels
     */
    @GET
    @Path("/demo")
    public Response demonstrateLogging() {
        LOG.trace("This is a TRACE level message");
        LOG.debug("This is a DEBUG level message");
        LOG.info("This is an INFO level message");
        LOG.warn("This is a WARN level message");
        LOG.error("This is an ERROR level message");

        Map<String, String> response = new HashMap<>();
        response.put("message", "Logging demonstration complete");
        response.put("note", "Check console output for log messages");

        return Response.ok(response).build();
    }

    /**
     * Demonstrates parameterized logging
     */
    @GET
    @Path("/parameterized")
    public Response parameterizedLogging(
            @QueryParam("user") @DefaultValue("Guest") String user,
            @QueryParam("action") @DefaultValue("view") String action
    ) {
        // Efficient parameterized logging
        LOG.infof("User %s performed action: %s", user, action);
        LOG.debugf("Debug info for user=%s, action=%s", user, action);

        Map<String, String> response = new HashMap<>();
        response.put("user", user);
        response.put("action", action);
        response.put("logged", "true");

        return Response.ok(response).build();
    }

    /**
     * Simulates an error for logging demonstration
     */
    @GET
    @Path("/error")
    public Response simulateError(@QueryParam("throw") @DefaultValue("false") boolean throwError) {
        try {
            if (throwError) {
                throw new RuntimeException("Simulated error for logging demonstration");
            }

            LOG.info("No error thrown, returning success");
            return Response.ok(Map.of("status", "success")).build();

        } catch (Exception e) {
            LOG.error("An error occurred during processing", e);
            LOG.errorf(e, "Error details: %s", e.getMessage());

            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("logged", "true");

            return Response.status(500).entity(errorResponse).build();
        }
    }

    /**
     * Demonstrates conditional logging
     */
    @GET
    @Path("/conditional")
    public Response conditionalLogging() {
        // Check if debug is enabled before expensive operation
        if (LOG.isDebugEnabled()) {
            String expensiveDebugInfo = generateExpensiveDebugInfo();
            LOG.debug("Expensive debug info: " + expensiveDebugInfo);
        }

        LOG.info("Conditional logging demonstration complete");

        return Response.ok(Map.of("message", "Check debug logs if enabled")).build();
    }

    /**
     * Simulates expensive operation for logging
     */
    private String generateExpensiveDebugInfo() {
        // Simulate expensive computation
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("Data-").append(i).append(",");
        }
        return sb.toString();
    }
}
