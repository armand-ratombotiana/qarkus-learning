package com.learning.health;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Readiness check verifies if the application is ready to receive traffic.
 * If this check fails, Kubernetes will not route traffic to the pod.
 */
@Readiness
@ApplicationScoped
public class ReadinessCheck implements HealthCheck {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReadinessCheck.class);

    @Override
    public HealthCheckResponse call() {
        LOGGER.debug("Readiness check called");

        try {
            // Check if application is ready
            if (isApplicationReady()) {
                return HealthCheckResponse.named("Application readiness check")
                        .up()
                        .withData("timestamp", System.currentTimeMillis())
                        .withData("status", "READY")
                        .build();
            } else {
                return HealthCheckResponse.named("Application readiness check")
                        .down()
                        .withData("status", "INITIALIZING")
                        .build();
            }
        } catch (Exception e) {
            LOGGER.error("Readiness check failed", e);
            return HealthCheckResponse.named("Application readiness check")
                    .down()
                    .withData("error", e.getMessage())
                    .build();
        }
    }

    /**
     * Checks if the application is ready to receive traffic.
     * This can include checks for:
     * - Database connectivity
     * - Cache availability
     * - External service connectivity
     * - Resource initialization
     *
     * @return true if application is ready
     */
    private boolean isApplicationReady() {
        // Check database connectivity
        if (!isDatabaseReady()) {
            LOGGER.warn("Database is not ready");
            return false;
        }

        // Check cache connectivity
        if (!isCacheReady()) {
            LOGGER.warn("Cache is not ready");
            return false;
        }

        // Check external services
        if (!areExternalServicesReady()) {
            LOGGER.warn("External services are not ready");
            return false;
        }

        return true;
    }

    /**
     * Checks if database is ready.
     *
     * @return true if database is ready
     */
    private boolean isDatabaseReady() {
        // In a real application, this would check actual database connectivity
        // For now, we assume it's always ready
        return true;
    }

    /**
     * Checks if cache is ready.
     *
     * @return true if cache is ready
     */
    private boolean isCacheReady() {
        // In a real application, this would check actual cache connectivity
        // For now, we assume it's always ready
        return true;
    }

    /**
     * Checks if external services are ready.
     *
     * @return true if external services are ready
     */
    private boolean areExternalServicesReady() {
        // In a real application, this would check connectivity to external services
        // For now, we assume they're always ready
        return true;
    }
}