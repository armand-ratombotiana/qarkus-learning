package com.learning.resource;

import com.learning.service.ConfigService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * REST resource for accessing configuration from ConfigMaps and Secrets.
 */
@Path("/api/config")
@Produces(MediaType.APPLICATION_JSON)
public class ConfigResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigResource.class);

    @Inject
    ConfigService configService;

    /**
     * Gets all configuration.
     *
     * @return configuration response
     */
    @GET
    public Response getAllConfig() {
        LOGGER.info("Getting all configuration");

        Map<String, Object> config = new HashMap<>();
        config.put("application", configService.getAppConfiguration());
        config.put("features", configService.getFeatureFlags());
        config.put("database", configService.getDatabaseConfig());
        config.put("api", configService.getApiConfig());
        config.put("kubernetes", configService.getKubernetesMetadata());

        return Response.ok(config).build();
    }

    /**
     * Gets application configuration.
     *
     * @return application config
     */
    @GET
    @Path("/app")
    public Response getAppConfig() {
        LOGGER.info("Getting application configuration");
        return Response.ok(configService.getAppConfiguration()).build();
    }

    /**
     * Gets feature flags.
     *
     * @return feature flags
     */
    @GET
    @Path("/features")
    public Response getFeatures() {
        LOGGER.info("Getting feature flags");
        return Response.ok(configService.getFeatureFlags()).build();
    }

    /**
     * Checks if a specific feature is enabled.
     *
     * @param featureName feature name
     * @return feature status
     */
    @GET
    @Path("/features/{featureName}")
    public Response isFeatureEnabled(@PathParam("featureName") String featureName) {
        LOGGER.info("Checking feature: {}", featureName);

        boolean enabled = configService.isFeatureEnabled(featureName);

        Map<String, Object> response = new HashMap<>();
        response.put("feature", featureName);
        response.put("enabled", enabled);

        return Response.ok(response).build();
    }

    /**
     * Gets database configuration (without sensitive data).
     *
     * @return database config
     */
    @GET
    @Path("/database")
    public Response getDatabaseConfig() {
        LOGGER.info("Getting database configuration");
        return Response.ok(configService.getDatabaseConfig()).build();
    }

    /**
     * Gets API configuration (without sensitive data).
     *
     * @return API config
     */
    @GET
    @Path("/api")
    public Response getApiConfig() {
        LOGGER.info("Getting API configuration");
        return Response.ok(configService.getApiConfig()).build();
    }

    /**
     * Gets Kubernetes metadata.
     *
     * @return Kubernetes metadata
     */
    @GET
    @Path("/kubernetes")
    public Response getKubernetesMetadata() {
        LOGGER.info("Getting Kubernetes metadata");
        return Response.ok(configService.getKubernetesMetadata()).build();
    }
}
