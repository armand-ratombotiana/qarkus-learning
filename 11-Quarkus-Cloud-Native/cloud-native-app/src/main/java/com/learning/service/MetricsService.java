package com.learning.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for custom application metrics.
 */
@ApplicationScoped
public class MetricsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MetricsService.class);

    private final Counter requestCounter;
    private final Counter errorCounter;
    private final Timer requestTimer;
    private final AtomicInteger activeRequests;
    private final AtomicLong lastRequestTimestamp;

    @Inject
    public MetricsService(MeterRegistry registry) {
        // Counter for total requests
        this.requestCounter = Counter.builder("app.requests.total")
                .description("Total number of requests")
                .tag("application", "cloud-native-app")
                .register(registry);

        // Counter for errors
        this.errorCounter = Counter.builder("app.errors.total")
                .description("Total number of errors")
                .tag("application", "cloud-native-app")
                .register(registry);

        // Timer for request duration
        this.requestTimer = Timer.builder("app.requests.duration")
                .description("Request processing time")
                .tag("application", "cloud-native-app")
                .register(registry);

        // Gauge for active requests
        this.activeRequests = new AtomicInteger(0);
        Gauge.builder("app.requests.active", activeRequests, AtomicInteger::get)
                .description("Number of active requests")
                .tag("application", "cloud-native-app")
                .register(registry);

        // Gauge for last request timestamp
        this.lastRequestTimestamp = new AtomicLong(System.currentTimeMillis());
        Gauge.builder("app.requests.last_timestamp", lastRequestTimestamp, AtomicLong::get)
                .description("Timestamp of last request")
                .tag("application", "cloud-native-app")
                .register(registry);

        LOGGER.info("Metrics service initialized");
    }

    /**
     * Increments the request counter.
     */
    public void incrementRequests() {
        requestCounter.increment();
        lastRequestTimestamp.set(System.currentTimeMillis());
        LOGGER.debug("Request counter incremented");
    }

    /**
     * Increments the error counter.
     */
    public void incrementErrors() {
        errorCounter.increment();
        LOGGER.debug("Error counter incremented");
    }

    /**
     * Records request processing time.
     *
     * @param duration processing duration
     */
    public void recordRequestDuration(Duration duration) {
        requestTimer.record(duration);
        LOGGER.debug("Recorded request duration: {} ms", duration.toMillis());
    }

    /**
     * Increments active requests.
     */
    public void incrementActiveRequests() {
        activeRequests.incrementAndGet();
        LOGGER.debug("Active requests: {}", activeRequests.get());
    }

    /**
     * Decrements active requests.
     */
    public void decrementActiveRequests() {
        activeRequests.decrementAndGet();
        LOGGER.debug("Active requests: {}", activeRequests.get());
    }

    /**
     * Gets current active requests count.
     *
     * @return active requests
     */
    public int getActiveRequests() {
        return activeRequests.get();
    }

    /**
     * Gets total request count.
     *
     * @return total requests
     */
    public double getTotalRequests() {
        return requestCounter.count();
    }

    /**
     * Gets total error count.
     *
     * @return total errors
     */
    public double getTotalErrors() {
        return errorCounter.count();
    }

    /**
     * Gets last request timestamp.
     *
     * @return timestamp in milliseconds
     */
    public long getLastRequestTimestamp() {
        return lastRequestTimestamp.get();
    }
}
