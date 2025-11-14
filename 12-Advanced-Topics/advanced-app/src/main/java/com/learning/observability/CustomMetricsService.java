package com.learning.observability;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for managing custom application metrics.
 */
@ApplicationScoped
public class CustomMetricsService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomMetricsService.class);

    private final Counter ordersProcessedCounter;
    private final Counter ordersFailedCounter;
    private final Counter customEventCounter;
    private final Counter slowOperationCounter;
    private final Timer operationTimer;
    private final AtomicInteger activeOperations;
    private final AtomicLong lastOperationTimestamp;

    @Inject
    public CustomMetricsService(MeterRegistry registry) {
        // Counters
        this.ordersProcessedCounter = Counter.builder("orders.processed.total")
                .description("Total number of orders processed")
                .tag("application", "advanced-app")
                .register(registry);

        this.ordersFailedCounter = Counter.builder("orders.failed.total")
                .description("Total number of failed orders")
                .tag("application", "advanced-app")
                .register(registry);

        this.customEventCounter = Counter.builder("custom.events.total")
                .description("Total number of custom events")
                .tag("application", "advanced-app")
                .register(registry);

        this.slowOperationCounter = Counter.builder("slow.operations.total")
                .description("Total number of slow operations")
                .tag("application", "advanced-app")
                .register(registry);

        // Timer
        this.operationTimer = Timer.builder("operations.duration")
                .description("Duration of operations")
                .tag("application", "advanced-app")
                .register(registry);

        // Gauges
        this.activeOperations = new AtomicInteger(0);
        Gauge.builder("operations.active", activeOperations, AtomicInteger::get)
                .description("Number of active operations")
                .tag("application", "advanced-app")
                .register(registry);

        this.lastOperationTimestamp = new AtomicLong(System.currentTimeMillis());
        Gauge.builder("operations.last_timestamp", lastOperationTimestamp, AtomicLong::get)
                .description("Timestamp of last operation")
                .tag("application", "advanced-app")
                .register(registry);

        LOGGER.info("Custom metrics service initialized");
    }

    /**
     * Records an order as processed.
     */
    public void recordOrderProcessed() {
        ordersProcessedCounter.increment();
        lastOperationTimestamp.set(System.currentTimeMillis());
        LOGGER.debug("Order processed metric recorded");
    }

    /**
     * Records a failed order.
     */
    public void recordOrderFailed() {
        ordersFailedCounter.increment();
        lastOperationTimestamp.set(System.currentTimeMillis());
        LOGGER.debug("Failed order metric recorded");
    }

    /**
     * Records a custom event.
     *
     * @param eventType type of event
     */
    public void recordCustomEvent(String eventType) {
        customEventCounter.increment();
        LOGGER.debug("Custom event recorded: {}", eventType);
    }

    /**
     * Records a slow operation.
     */
    public void recordSlowOperation() {
        slowOperationCounter.increment();
        LOGGER.debug("Slow operation recorded");
    }

    /**
     * Records operation duration.
     *
     * @param duration duration to record
     */
    public void recordOperationDuration(Duration duration) {
        operationTimer.record(duration);
        LOGGER.debug("Operation duration recorded: {} ms", duration.toMillis());
    }

    /**
     * Increments active operations.
     */
    public void incrementActiveOperations() {
        activeOperations.incrementAndGet();
        LOGGER.debug("Active operations: {}", activeOperations.get());
    }

    /**
     * Decrements active operations.
     */
    public void decrementActiveOperations() {
        activeOperations.decrementAndGet();
        LOGGER.debug("Active operations: {}", activeOperations.get());
    }

    /**
     * Gets a summary of all metrics.
     *
     * @return metrics summary
     */
    public Map<String, Object> getMetricsSummary() {
        Map<String, Object> summary = new HashMap<>();

        // Counters
        summary.put("ordersProcessed", ordersProcessedCounter.count());
        summary.put("ordersFailed", ordersFailedCounter.count());
        summary.put("customEvents", customEventCounter.count());
        summary.put("slowOperations", slowOperationCounter.count());

        // Gauges
        summary.put("activeOperations", activeOperations.get());
        summary.put("lastOperationTimestamp", lastOperationTimestamp.get());

        // Timer statistics
        summary.put("operationCount", operationTimer.count());
        summary.put("operationTotalTime", operationTimer.totalTime(java.util.concurrent.TimeUnit.MILLISECONDS));
        summary.put("operationMaxTime", operationTimer.max(java.util.concurrent.TimeUnit.MILLISECONDS));
        summary.put("operationMeanTime", operationTimer.mean(java.util.concurrent.TimeUnit.MILLISECONDS));

        // Calculate success rate
        double totalOrders = ordersProcessedCounter.count() + ordersFailedCounter.count();
        double successRate = totalOrders > 0
                ? (ordersProcessedCounter.count() / totalOrders) * 100
                : 100.0;
        summary.put("successRate", String.format("%.2f%%", successRate));

        return summary;
    }

    /**
     * Gets total orders processed.
     *
     * @return orders processed
     */
    public double getOrdersProcessed() {
        return ordersProcessedCounter.count();
    }

    /**
     * Gets total failed orders.
     *
     * @return failed orders
     */
    public double getOrdersFailed() {
        return ordersFailedCounter.count();
    }

    /**
     * Gets active operations count.
     *
     * @return active operations
     */
    public int getActiveOperations() {
        return activeOperations.get();
    }
}
