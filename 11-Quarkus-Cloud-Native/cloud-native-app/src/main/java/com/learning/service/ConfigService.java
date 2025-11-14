package com.learning.service;

import com.learning.config.AppConfiguration;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Service for accessing configuration from ConfigMaps and Secrets.
 */
@ApplicationScoped
public class ConfigService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigService.class);

    @Inject
    AppConfiguration appConfig;

    @ConfigProperty(name = "kubernetes.namespace", defaultValue = "default")
    String namespace;

    @ConfigProperty(name = "kubernetes.pod.name", defaultValue = "unknown")
    String podName;

    @ConfigProperty(name = "kubernetes.node.name", defaultValue = "unknown")
    String nodeName;

    /**
     * Gets application configuration as a map.
     *
     * @return configuration map
     */
    public Map<String, Object> getAppConfiguration() {
        LOGGER.info("Retrieving application configuration");

        Map<String, Object> config = new HashMap<>();
        config.put("name", appConfig.name());
        config.put("version", appConfig.version());
        config.put("environment", appConfig.environment());

        return config;
    }

    /**
     * Gets feature flags configuration.
     *
     * @return feature flags map
     */
    public Map<String, Boolean> getFeatureFlags() {
        LOGGER.info("Retrieving feature flags");

        Map<String, Boolean> features = new HashMap<>();
        features.put("newUi", appConfig.features().newUi());
        features.put("betaFeatures", appConfig.features().betaFeatures());
        features.put("maintenanceMode", appConfig.features().maintenanceMode());

        return features;
    }

    /**
     * Gets database configuration (without sensitive data).
     *
     * @return database config map
     */
    public Map<String, Object> getDatabaseConfig() {
        LOGGER.info("Retrieving database configuration");

        Map<String, Object> dbConfig = new HashMap<>();
        dbConfig.put("url", maskSensitiveData(appConfig.database().url()));
        dbConfig.put("username", appConfig.database().username());
        dbConfig.put("poolSize", appConfig.database().poolSize());
        // Don't expose password
        dbConfig.put("passwordConfigured", !appConfig.database().password().isEmpty());

        return dbConfig;
    }

    /**
     * Gets API configuration (without sensitive data).
     *
     * @return API config map
     */
    public Map<String, Object> getApiConfig() {
        LOGGER.info("Retrieving API configuration");

        Map<String, Object> apiConfig = new HashMap<>();
        apiConfig.put("timeout", appConfig.api().timeout());
        apiConfig.put("keyConfigured", !appConfig.api().key().isEmpty());
        apiConfig.put("secretConfigured", !appConfig.api().secret().isEmpty());

        return apiConfig;
    }

    /**
     * Gets Kubernetes metadata.
     *
     * @return Kubernetes metadata map
     */
    public Map<String, String> getKubernetesMetadata() {
        LOGGER.info("Retrieving Kubernetes metadata");

        Map<String, String> metadata = new HashMap<>();
        metadata.put("namespace", namespace);
        metadata.put("podName", podName);
        metadata.put("nodeName", nodeName);

        return metadata;
    }

    /**
     * Checks if a feature is enabled.
     *
     * @param featureName feature name
     * @return true if enabled
     */
    public boolean isFeatureEnabled(String featureName) {
        LOGGER.debug("Checking if feature '{}' is enabled", featureName);

        return switch (featureName.toLowerCase()) {
            case "newui", "new-ui" -> appConfig.features().newUi();
            case "beta", "beta-features" -> appConfig.features().betaFeatures();
            case "maintenance", "maintenance-mode" -> appConfig.features().maintenanceMode();
            default -> false;
        };
    }

    /**
     * Gets the database connection string (for internal use only).
     *
     * @return database URL
     */
    public String getDatabaseUrl() {
        return appConfig.database().url();
    }

    /**
     * Gets the API key (for internal use only).
     *
     * @return API key
     */
    public Optional<String> getApiKey() {
        String key = appConfig.api().key();
        return key.isEmpty() ? Optional.empty() : Optional.of(key);
    }

    /**
     * Gets the API secret (for internal use only).
     *
     * @return API secret
     */
    public Optional<String> getApiSecret() {
        String secret = appConfig.api().secret();
        return secret.isEmpty() ? Optional.empty() : Optional.of(secret);
    }

    /**
     * Masks sensitive data for logging.
     *
     * @param data sensitive data
     * @return masked data
     */
    private String maskSensitiveData(String data) {
        if (data == null || data.isEmpty()) {
            return "";
        }

        if (data.length() <= 8) {
            return "***";
        }

        return data.substring(0, 4) + "..." + data.substring(data.length() - 4);
    }
}
