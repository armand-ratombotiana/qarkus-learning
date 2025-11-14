package com.learning.health;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Liveness check verifies if the application is running.
 * If this check fails, Kubernetes will restart the pod.
 */
@Liveness
@ApplicationScoped
public class LivenessCheck implements HealthCheck {

    private static final Logger LOGGER = LoggerFactory.getLogger(LivenessCheck.class);

    @Override
    public HealthCheckResponse call() {
        LOGGER.debug("Liveness check called");

        try {
            // Check if application is running
            if (isApplicationRunning()) {
                return HealthCheckResponse.named("Application liveness check")
                        .up()
                        .withData("timestamp", System.currentTimeMillis())
                        .withData("uptime", getUptime())
                        .build();
            } else {
                return HealthCheckResponse.named("Application liveness check")
                        .down()
                        .build();
            }
        } catch (Exception e) {
            LOGGER.error("Liveness check failed", e);
            return HealthCheckResponse.named("Application liveness check")
                    .down()
                    .withData("error", e.getMessage())
                    .build();
        }
    }

    /**
     * Checks if the application is running.
     *
     * @return true if application is running
     */
    private boolean isApplicationRunning() {
        // Simple check - can be extended with more sophisticated logic
        return true;
    }

    /**
     * Gets application uptime in seconds.
     *
     * @return uptime in seconds
     */
    private long getUptime() {
        return System.currentTimeMillis() / 1000;
    }
}