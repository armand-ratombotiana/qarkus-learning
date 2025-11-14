package com.learning.resource;

import com.learning.model.OrderEvent;
import com.learning.producer.OrderProducer;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * OrderResource provides REST endpoints for order management.
 * Orders are published to Kafka for asynchronous processing.
 */
@Path("/api/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderResource.class);

    @Inject
    OrderProducer orderProducer;

    /**
     * Creates a new order and publishes it to Kafka.
     *
     * @param orderEvent the order event to create
     * @return a Uni containing the created order with HTTP 201
     */
    @POST
    @Path("/create")
    public Uni<Response> createOrder(OrderEvent orderEvent) {
        LOGGER.info("Creating new order: {}", orderEvent);

        // Generate order ID if not provided
        if (orderEvent.getOrderId() == null || orderEvent.getOrderId().isEmpty()) {
            orderEvent.setOrderId(UUID.randomUUID().toString());
        }

        // Validate order
        if (orderEvent.getCustomerId() == null || orderEvent.getCustomerId().isEmpty()) {
            LOGGER.error("Invalid order: missing customer ID");
            return Uni.createFrom().item(
                    Response.status(Response.Status.BAD_REQUEST)
                            .entity("Customer ID is required")
                            .build()
            );
        }

        if (orderEvent.getTotalAmount() == null || orderEvent.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            LOGGER.error("Invalid order: invalid total amount");
            return Uni.createFrom().item(
                    Response.status(Response.Status.BAD_REQUEST)
                            .entity("Total amount must be greater than 0")
                            .build()
            );
        }

        // Publish order event
        return orderProducer.publishAndReturn(orderEvent)
                .map(publishedOrder -> Response.status(Response.Status.CREATED)
                        .entity(publishedOrder)
                        .build())
                .onFailure().recoverWithItem(throwable -> {
                    LOGGER.error("Failed to create order", throwable);
                    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                            .entity("Failed to create order: " + throwable.getMessage())
                            .build();
                });
    }

    /**
     * Gets order status (simulated - in real app would query a database).
     *
     * @param orderId the order ID
     * @return a Uni containing the order status
     */
    @GET
    @Path("/{orderId}/status")
    public Uni<Response> getOrderStatus(@PathParam("orderId") String orderId) {
        LOGGER.info("Getting status for order: {}", orderId);

        // In a real application, this would query a database
        // For now, return a simulated response
        OrderEvent order = new OrderEvent();
        order.setOrderId(orderId);
        order.setStatus("PROCESSING");

        return Uni.createFrom().item(
                Response.ok(order).build()
        );
    }

    /**
     * Health check endpoint for orders service.
     *
     * @return a Uni containing the health status
     */
    @GET
    @Path("/health")
    public Uni<Response> health() {
        return Uni.createFrom().item(
                Response.ok("{\"status\": \"UP\", \"service\": \"order-service\"}").build()
        );
    }
}