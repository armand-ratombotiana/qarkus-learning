package com.learning.resource;

import com.learning.service.MetricsService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;

/**
 * CloudNativeResource provides endpoints for cloud-native applications.
 */
@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
public class CloudNativeResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(CloudNativeResource.class);

    @Inject
    MetricsService metricsService;

    /**
     * Gets application information.
     *
     * @return application info
     */
    @GET
    @Path("/info")
    public Response getInfo() {
        Instant start = Instant.now();
        metricsService.incrementRequests();
        metricsService.incrementActiveRequests();

        try {
            LOGGER.info("Info endpoint called");

            String response = "{" +
                    "\"name\": \"Cloud Native App\"," +
                    "\"version\": \"1.0.0\"," +
                    "\"environment\": \"" + getEnvironment() + "\"," +
                    "\"timestamp\": " + System.currentTimeMillis() + "," +
                    "\"hostname\": \"" + getHostname() + "\"" +
                    "}";

            return Response.ok(response).build();
        } finally {
            metricsService.decrementActiveRequests();
            metricsService.recordRequestDuration(Duration.between(start, Instant.now()));
        }
    }

    /**
     * Gets application version.
     *
     * @return version info
     */
    @GET
    @Path("/version")
    public Response getVersion() {
        LOGGER.info("Version endpoint called");
        
        return Response.ok("{" +
                "\"version\": \"1.0.0\"," +
                "\"buildTime\": \"2025-01-13T10:00:00Z\"," +
                "\"gitCommit\": \"abc123def456\"" +
                "}").build();
    }

    /**
     * Gets system information.
     *
     * @return system info
     */
    @GET
    @Path("/system")
    public Response getSystemInfo() {
        LOGGER.info("System info endpoint called");
        
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        
        return Response.ok("{" +
                "\"javaVersion\": \"" + System.getProperty("java.version") + "\"," +
                "\"osName\": \"" + System.getProperty("os.name") + "\"," +
                "\"osVersion\": \"" + System.getProperty("os.version") + "\"," +
                "\"processors\": " + runtime.availableProcessors() + "," +
                "\"totalMemory\": " + totalMemory + "," +
                "\"freeMemory\": " + freeMemory + "," +
                "\"usedMemory\": " + usedMemory + "," +
                "\"memoryUsagePercent\": " + ((usedMemory * 100) / totalMemory) +
                "}").build();
    }

    /**
     * Gets environment information.
     *
     * @return environment info
     */
    @GET
    @Path("/environment")
    public Response getEnvironmentInfo() {
        LOGGER.info("Environment endpoint called");
        
        return Response.ok("{" +
                "\"environment\": \"" + getEnvironment() + "\"," +
                "\"profile\": \"" + getProfile() + "\"," +
                "\"timezone\": \"" + System.getProperty("user.timezone") + "\"," +
                "\"locale\": \"" + System.getProperty("user.language") + "\"" +
                "}").build();
    }

    /**
     * Gets current environment (dev, test, prod).
     *
     * @return environment name
     */
    private String getEnvironment() {
        String env = System.getenv("ENVIRONMENT");
        return env != null ? env : "development";
    }

    /**
     * Gets current profile.
     *
     * @return profile name
     */
    private String getProfile() {
        String profile = System.getenv("QUARKUS_PROFILE");
        return profile != null ? profile : "default";
    }

    /**
     * Gets hostname.
     *
     * @return hostname
     */
    private String getHostname() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "unknown";
        }
    }
}