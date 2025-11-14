package com.learning.observability;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * REST resource demonstrating observability features.
 */
@Path("/api/observability")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ObservabilityResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(ObservabilityResource.class);

    @Inject
    TracingService tracingService;

    @Inject
    CustomMetricsService metricsService;

    /**
     * Processes an order with distributed tracing.
     *
     * @param orderId order ID
     * @return processing result
     */
    @POST
    @Path("/trace/order/{orderId}")
    public Response processOrder(@PathParam("orderId") String orderId) {
        LOGGER.info("Processing order via API: {}", orderId);

        try {
            Map<String, Object> result = tracingService.processOrder(orderId);
            metricsService.recordOrderProcessed();
            return Response.ok(result).build();
        } catch (Exception e) {
            LOGGER.error("Failed to process order: {}", orderId, e);
            metricsService.recordOrderFailed();
            return Response.serverError()
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    /**
     * Executes a custom traced operation.
     *
     * @param request operation request
     * @return operation result
     */
    @POST
    @Path("/trace/custom")
    public Response customTracedOperation(Map<String, String> request) {
        String operationName = request.getOrDefault("operation", "customOperation");
        LOGGER.info("Executing custom traced operation: {}", operationName);

        Map<String, String> attributes = new HashMap<>();
        attributes.put("operation.type", "custom");
        attributes.put("operation.user", request.getOrDefault("user", "anonymous"));

        try {
            String result = tracingService.executeWithSpan(
                    operationName,
                    attributes,
                    () -> "Operation completed successfully"
            );

            return Response.ok(Map.of("result", result)).build();
        } catch (Exception e) {
            LOGGER.error("Custom operation failed", e);
            return Response.serverError()
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    /**
     * Gets custom metrics.
     *
     * @return metrics data
     */
    @GET
    @Path("/metrics")
    public Response getMetrics() {
        LOGGER.info("Retrieving custom metrics");

        Map<String, Object> metrics = metricsService.getMetricsSummary();
        return Response.ok(metrics).build();
    }

    /**
     * Records a custom event.
     *
     * @param request event request
     * @return confirmation
     */
    @POST
    @Path("/metrics/event")
    public Response recordEvent(Map<String, String> request) {
        String eventType = request.getOrDefault("type", "custom_event");
        LOGGER.info("Recording custom event: {}", eventType);

        metricsService.recordCustomEvent(eventType);

        return Response.ok(Map.of(
                "message", "Event recorded successfully",
                "eventType", eventType
        )).build();
    }

    /**
     * Simulates a slow operation for testing.
     *
     * @param durationMs duration in milliseconds
     * @return result
     */
    @GET
    @Path("/test/slow/{duration}")
    public Response slowOperation(@PathParam("duration") int durationMs) {
        LOGGER.info("Simulating slow operation: {}ms", durationMs);

        metricsService.recordSlowOperation();

        try {
            Thread.sleep(durationMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return Response.ok(Map.of(
                "duration", durationMs,
                "message", "Operation completed"
        )).build();
    }

    /**
     * Gets health status with custom checks.
     *
     * @return health status
     */
    @GET
    @Path("/health")
    public Response getHealthStatus() {
        LOGGER.debug("Checking health status");

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", System.currentTimeMillis());
        health.put("metrics", metricsService.getMetricsSummary());

        return Response.ok(health).build();
    }
}
