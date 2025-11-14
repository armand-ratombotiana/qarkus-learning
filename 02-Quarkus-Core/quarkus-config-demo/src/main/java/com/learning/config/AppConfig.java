package com.learning.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.WithName;

import java.util.Optional;

/**
 * Type-safe configuration mapping for application settings
 */
@ConfigMapping(prefix = "app")
public interface AppConfig {

    String name();

    String version();

    Optional<String> description();

    String environment();

    @WithDefault("false")
    boolean debug();

    Features features();

    Database database();

    Email email();

    interface Features {
        @WithDefault("false")
        boolean authentication();

        @WithDefault("true")
        boolean caching();

        @WithDefault("true")
        boolean metrics();

        String notifications();
    }

    interface Database {
        String url();

        String username();

        @WithName("max-connections")
        @WithDefault("10")
        int maxConnections();

        @WithDefault("30s")
        String timeout();
    }

    interface Email {
        String host();

        @WithDefault("587")
        int port();

        String from();

        @WithDefault("true")
        boolean enabled();
    }
}
