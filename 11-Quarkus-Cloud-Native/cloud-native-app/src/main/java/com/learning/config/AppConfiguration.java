package com.learning.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithName;

/**
 * Application configuration mapped from ConfigMap and environment variables.
 */
@ConfigMapping(prefix = "app")
public interface AppConfiguration {

    /**
     * Application name.
     */
    @WithName("name")
    @WithDefault("Cloud Native App")
    String name();

    /**
     * Application version.
     */
    @WithName("version")
    @WithDefault("1.0.0")
    String version();

    /**
     * Environment (dev, test, prod).
     */
    @WithName("environment")
    @WithDefault("development")
    String environment();

    /**
     * Feature flags configuration.
     */
    Features features();

    /**
     * Database configuration.
     */
    Database database();

    /**
     * API configuration.
     */
    Api api();

    /**
     * Feature flags.
     */
    interface Features {
        @WithName("new-ui")
        @WithDefault("false")
        boolean newUi();

        @WithName("beta-features")
        @WithDefault("false")
        boolean betaFeatures();

        @WithName("maintenance-mode")
        @WithDefault("false")
        boolean maintenanceMode();
    }

    /**
     * Database configuration.
     */
    interface Database {
        @WithName("url")
        @WithDefault("jdbc:postgresql://localhost:5432/appdb")
        String url();

        @WithName("username")
        @WithDefault("postgres")
        String username();

        @WithName("password")
        @WithDefault("postgres")
        String password();

        @WithName("pool-size")
        @WithDefault("10")
        int poolSize();
    }

    /**
     * API configuration.
     */
    interface Api {
        @WithName("key")
        @WithDefault("")
        String key();

        @WithName("secret")
        @WithDefault("")
        String secret();

        @WithName("timeout")
        @WithDefault("30")
        int timeout();
    }
}
