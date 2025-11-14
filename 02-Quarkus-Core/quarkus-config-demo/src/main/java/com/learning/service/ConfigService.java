package com.learning.service;

import com.learning.config.AppConfig;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

/**
 * Service demonstrating configuration usage
 */
@ApplicationScoped
public class ConfigService {

    private static final Logger LOG = Logger.getLogger(ConfigService.class);

    @Inject
    AppConfig appConfig;

    /**
     * Check if a feature is enabled
     */
    public boolean isFeatureEnabled(String featureName) {
        LOG.debugf("Checking if feature %s is enabled", featureName);

        return switch (featureName.toLowerCase()) {
            case "authentication" -> appConfig.features().authentication();
            case "caching" -> appConfig.features().caching();
            case "metrics" -> appConfig.features().metrics();
            default -> false;
        };
    }

    /**
     * Get application information
     */
    public String getApplicationInfo() {
        return String.format("%s v%s (%s)",
                appConfig.name(),
                appConfig.version(),
                appConfig.environment());
    }

    /**
     * Validate configuration
     */
    public boolean validateConfiguration() {
        LOG.info("Validating application configuration");

        try {
            // Validate required fields
            if (appConfig.name() == null || appConfig.name().isEmpty()) {
                LOG.error("Application name is not configured");
                return false;
            }

            if (appConfig.database().url() == null) {
                LOG.error("Database URL is not configured");
                return false;
            }

            LOG.info("Configuration validation successful");
            return true;

        } catch (Exception e) {
            LOG.error("Configuration validation failed", e);
            return false;
        }
    }
}
