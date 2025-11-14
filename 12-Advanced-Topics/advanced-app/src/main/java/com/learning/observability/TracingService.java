package com.learning.observability;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Service demonstrating OpenTelemetry distributed tracing.
 */
@ApplicationScoped
public class TracingService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TracingService.class);
    private static final Random RANDOM = new Random();

    @Inject
    Tracer tracer;

    /**
     * Simulates a complex operation with multiple spans.
     *
     * @param orderId order ID
     * @return processing result
     */
    public Map<String, Object> processOrder(String orderId) {
        Span parentSpan = tracer.spanBuilder("processOrder")
                .setAttribute("order.id", orderId)
                .startSpan();

        try (Scope scope = parentSpan.makeCurrent()) {
            LOGGER.info("Processing order: {}", orderId);

            // Step 1: Validate order
            validateOrder(orderId);

            // Step 2: Check inventory
            boolean inventoryAvailable = checkInventory(orderId);

            // Step 3: Process payment
            String paymentStatus = processPayment(orderId);

            // Step 4: Create shipment
            String shipmentId = createShipment(orderId);

            // Step 5: Send notification
            sendNotification(orderId, shipmentId);

            Map<String, Object> result = new HashMap<>();
            result.put("orderId", orderId);
            result.put("status", "SUCCESS");
            result.put("inventoryAvailable", inventoryAvailable);
            result.put("paymentStatus", paymentStatus);
            result.put("shipmentId", shipmentId);
            result.put("timestamp", Instant.now().toEpochMilli());

            parentSpan.setAttribute("order.status", "success");
            parentSpan.addEvent("Order processed successfully");

            return result;

        } catch (Exception e) {
            parentSpan.recordException(e);
            parentSpan.setAttribute("order.status", "failed");
            LOGGER.error("Failed to process order: {}", orderId, e);
            throw e;
        } finally {
            parentSpan.end();
        }
    }

    /**
     * Validates the order.
     */
    private void validateOrder(String orderId) {
        Span span = tracer.spanBuilder("validateOrder")
                .setAttribute("order.id", orderId)
                .startSpan();

        try (Scope scope = span.makeCurrent()) {
            LOGGER.debug("Validating order: {}", orderId);

            // Simulate validation work
            simulateWork(50, 150);

            span.setAttribute("validation.result", "valid");
            span.addEvent("Order validation completed");

        } catch (Exception e) {
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    /**
     * Checks inventory availability.
     */
    private boolean checkInventory(String orderId) {
        Span span = tracer.spanBuilder("checkInventory")
                .setAttribute("order.id", orderId)
                .startSpan();

        try (Scope scope = span.makeCurrent()) {
            LOGGER.debug("Checking inventory for order: {}", orderId);

            // Simulate inventory check
            simulateWork(100, 300);

            boolean available = RANDOM.nextBoolean();
            span.setAttribute("inventory.available", available);
            span.setAttribute("inventory.items", RANDOM.nextInt(10) + 1);

            if (available) {
                span.addEvent("Inventory available");
            } else {
                span.addEvent("Inventory unavailable");
            }

            return available;

        } catch (Exception e) {
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    /**
     * Processes payment.
     */
    private String processPayment(String orderId) {
        Span span = tracer.spanBuilder("processPayment")
                .setAttribute("order.id", orderId)
                .startSpan();

        try (Scope scope = span.makeCurrent()) {
            LOGGER.debug("Processing payment for order: {}", orderId);

            // Simulate payment processing
            simulateWork(200, 500);

            String paymentId = "PAY-" + System.currentTimeMillis();
            span.setAttribute("payment.id", paymentId);
            span.setAttribute("payment.amount", 99.99);
            span.setAttribute("payment.currency", "USD");
            span.addEvent("Payment processed successfully");

            return "SUCCESS";

        } catch (Exception e) {
            span.recordException(e);
            span.setAttribute("payment.status", "failed");
            throw e;
        } finally {
            span.end();
        }
    }

    /**
     * Creates shipment.
     */
    private String createShipment(String orderId) {
        Span span = tracer.spanBuilder("createShipment")
                .setAttribute("order.id", orderId)
                .startSpan();

        try (Scope scope = span.makeCurrent()) {
            LOGGER.debug("Creating shipment for order: {}", orderId);

            // Simulate shipment creation
            simulateWork(100, 200);

            String shipmentId = "SHIP-" + System.currentTimeMillis();
            span.setAttribute("shipment.id", shipmentId);
            span.setAttribute("shipment.carrier", "FastShip");
            span.setAttribute("shipment.estimated_days", 3);
            span.addEvent("Shipment created");

            return shipmentId;

        } catch (Exception e) {
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    /**
     * Sends notification.
     */
    private void sendNotification(String orderId, String shipmentId) {
        Span span = tracer.spanBuilder("sendNotification")
                .setAttribute("order.id", orderId)
                .setAttribute("shipment.id", shipmentId)
                .startSpan();

        try (Scope scope = span.makeCurrent()) {
            LOGGER.debug("Sending notification for order: {}", orderId);

            // Simulate notification sending
            simulateWork(50, 100);

            span.setAttribute("notification.type", "email");
            span.setAttribute("notification.sent", true);
            span.addEvent("Notification sent successfully");

        } catch (Exception e) {
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }

    /**
     * Simulates work by sleeping for a random duration.
     */
    private void simulateWork(int minMs, int maxMs) {
        try {
            int duration = RANDOM.nextInt(maxMs - minMs) + minMs;
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Work interrupted", e);
        }
    }

    /**
     * Creates a custom span with attributes.
     */
    public <T> T executeWithSpan(String spanName, Map<String, String> attributes,
                                   java.util.function.Supplier<T> operation) {
        Span span = tracer.spanBuilder(spanName).startSpan();

        // Add custom attributes
        attributes.forEach(span::setAttribute);

        try (Scope scope = span.makeCurrent()) {
            T result = operation.get();
            span.setAttribute("operation.status", "success");
            return result;
        } catch (Exception e) {
            span.recordException(e);
            span.setAttribute("operation.status", "failed");
            throw e;
        } finally {
            span.end();
        }
    }
}
