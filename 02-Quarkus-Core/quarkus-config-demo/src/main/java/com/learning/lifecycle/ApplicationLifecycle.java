package com.learning.lifecycle;

import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.jboss.logging.Logger;

/**
 * Demonstrates application lifecycle management
 */
@ApplicationScoped
public class ApplicationLifecycle {

    private static final Logger LOG = Logger.getLogger(ApplicationLifecycle.class);

    /**
     * Called when application starts
     */
    void onStart(@Observes StartupEvent ev) {
        LOG.info("==================================================");
        LOG.info("  Application is starting...");
        LOG.info("  Environment: " + System.getProperty("quarkus.profile", "unknown"));
        LOG.info("  Performing initialization tasks");
        LOG.info("==================================================");

        // Perform startup tasks
        initializeCache();
        loadConfiguration();
        registerShutdownHook();
    }

    /**
     * Called when application stops
     */
    void onStop(@Observes ShutdownEvent ev) {
        LOG.info("==================================================");
        LOG.info("  Application is shutting down...");
        LOG.info("  Performing cleanup tasks");
        LOG.info("==================================================");

        // Perform cleanup tasks
        cleanupCache();
        closeConnections();
        LOG.info("Shutdown complete");
    }

    private void initializeCache() {
        LOG.info("Initializing application cache...");
        // Cache initialization logic
    }

    private void loadConfiguration() {
        LOG.info("Loading application configuration...");
        // Configuration loading logic
    }

    private void registerShutdownHook() {
        LOG.debug("Registering shutdown hooks...");
        // Shutdown hook registration
    }

    private void cleanupCache() {
        LOG.info("Cleaning up cache...");
        // Cache cleanup logic
    }

    private void closeConnections() {
        LOG.info("Closing connections...");
        // Connection cleanup logic
    }
}
