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

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * REST resource for custom metrics.
 */
@Path("/api/metrics")
@Produces(MediaType.APPLICATION_JSON)
public class MetricsResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(MetricsResource.class);

    @Inject
    MetricsService metricsService;

    /**
     * Gets custom application metrics.
     *
     * @return metrics response
     */
    @GET
    public Response getMetrics() {
        LOGGER.info("Getting custom application metrics");

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalRequests", metricsService.getTotalRequests());
        metrics.put("totalErrors", metricsService.getTotalErrors());
        metrics.put("activeRequests", metricsService.getActiveRequests());
        metrics.put("lastRequestTimestamp", metricsService.getLastRequestTimestamp());
        metrics.put("lastRequestTime", Instant.ofEpochMilli(metricsService.getLastRequestTimestamp()).toString());

        // Calculate error rate
        double totalRequests = metricsService.getTotalRequests();
        double totalErrors = metricsService.getTotalErrors();
        double errorRate = totalRequests > 0 ? (totalErrors / totalRequests) * 100 : 0;
        metrics.put("errorRatePercent", String.format("%.2f", errorRate));

        return Response.ok(metrics).build();
    }

    /**
     * Gets active requests count.
     *
     * @return active requests
     */
    @GET
    @Path("/active")
    public Response getActiveRequests() {
        LOGGER.info("Getting active requests count");

        Map<String, Object> response = new HashMap<>();
        response.put("activeRequests", metricsService.getActiveRequests());
        response.put("timestamp", System.currentTimeMillis());

        return Response.ok(response).build();
    }

    /**
     * Gets error statistics.
     *
     * @return error stats
     */
    @GET
    @Path("/errors")
    public Response getErrorStats() {
        LOGGER.info("Getting error statistics");

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalErrors", metricsService.getTotalErrors());
        stats.put("totalRequests", metricsService.getTotalRequests());

        double totalRequests = metricsService.getTotalRequests();
        double totalErrors = metricsService.getTotalErrors();
        double errorRate = totalRequests > 0 ? (totalErrors / totalRequests) * 100 : 0;

        stats.put("errorRatePercent", String.format("%.2f", errorRate));
        stats.put("successRatePercent", String.format("%.2f", 100 - errorRate));

        return Response.ok(stats).build();
    }
}
