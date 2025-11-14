package com.learning.lifecycle;

import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Liveness;
import org.eclipse.microprofile.health.Readiness;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Custom health checks for application monitoring
 */
public class CustomHealthCheck {

    /**
     * Liveness probe - checks if application is running
     */
    @Liveness
    @ApplicationScoped
    public static class LivenessCheck implements HealthCheck {

        @Override
        public HealthCheckResponse call() {
            return HealthCheckResponse
                    .named("Application Liveness")
                    .up()
                    .withData("status", "Application is alive and running")
                    .build();
        }
    }

    /**
     * Readiness probe - checks if application is ready to accept requests
     */
    @Readiness
    @ApplicationScoped
    public static class ReadinessCheck implements HealthCheck {

        @Override
        public HealthCheckResponse call() {
            // Check if application is ready
            boolean isReady = checkDependencies();

            if (isReady) {
                return HealthCheckResponse
                        .named("Application Readiness")
                        .up()
                        .withData("status", "Application is ready")
                        .withData("dependencies", "All systems operational")
                        .build();
            } else {
                return HealthCheckResponse
                        .named("Application Readiness")
                        .down()
                        .withData("status", "Application not ready")
                        .withData("reason", "Waiting for dependencies")
                        .build();
            }
        }

        private boolean checkDependencies() {
            // In real application, check database, external services, etc.
            return true;
        }
    }
}
