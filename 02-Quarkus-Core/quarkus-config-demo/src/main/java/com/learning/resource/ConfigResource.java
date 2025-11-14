package com.learning.resource;

import com.learning.config.AppConfig;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * REST endpoint demonstrating configuration access
 */
@Path("/api/config")
@Produces(MediaType.APPLICATION_JSON)
public class ConfigResource {

    private static final Logger LOG = Logger.getLogger(ConfigResource.class);

    @Inject
    AppConfig appConfig;

    @ConfigProperty(name = "app.name")
    String appName;

    @ConfigProperty(name = "app.environment", defaultValue = "unknown")
    String environment;

    @ConfigProperty(name = "quarkus.http.port")
    int httpPort;

    /**
     * Get all application configuration
     */
    @GET
    @Path("/all")
    public Map<String, Object> getAllConfig() {
        LOG.info("Fetching all configuration");

        Map<String, Object> config = new HashMap<>();
        config.put("name", appConfig.name());
        config.put("version", appConfig.version());
        config.put("description", appConfig.description().orElse("No description"));
        config.put("environment", appConfig.environment());
        config.put("debug", appConfig.debug());
        config.put("httpPort", httpPort);

        return config;
    }

    /**
     * Get feature flags
     */
    @GET
    @Path("/features")
    public Map<String, Object> getFeatures() {
        LOG.info("Fetching feature flags");

        Map<String, Object> features = new HashMap<>();
        features.put("authentication", appConfig.features().authentication());
        features.put("caching", appConfig.features().caching());
        features.put("metrics", appConfig.features().metrics());
        features.put("notifications", appConfig.features().notifications());

        return features;
    }

    /**
     * Get database configuration
     */
    @GET
    @Path("/database")
    public Map<String, Object> getDatabaseConfig() {
        LOG.info("Fetching database configuration");

        Map<String, Object> dbConfig = new HashMap<>();
        dbConfig.put("url", appConfig.database().url());
        dbConfig.put("username", appConfig.database().username());
        dbConfig.put("maxConnections", appConfig.database().maxConnections());
        dbConfig.put("timeout", appConfig.database().timeout());

        return dbConfig;
    }

    /**
     * Get email configuration
     */
    @GET
    @Path("/email")
    public Map<String, Object> getEmailConfig() {
        LOG.info("Fetching email configuration");

        Map<String, Object> emailConfig = new HashMap<>();
        emailConfig.put("host", appConfig.email().host());
        emailConfig.put("port", appConfig.email().port());
        emailConfig.put("from", appConfig.email().from());
        emailConfig.put("enabled", appConfig.email().enabled());

        return emailConfig;
    }

    /**
     * Get current environment info
     */
    @GET
    @Path("/environment")
    public Map<String, Object> getEnvironment() {
        LOG.infof("Environment: %s, Debug: %s", environment, appConfig.debug());

        Map<String, Object> env = new HashMap<>();
        env.put("environment", environment);
        env.put("debug", appConfig.debug());
        env.put("name", appName);

        return env;
    }
}
