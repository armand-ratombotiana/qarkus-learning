package com.learning;

import com.learning.model.OrderEvent;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit5.QuarkusTest;
import io.quarkus.test.kafka.InjectKafkaCompanion;
import io.quarkus.test.kafka.KafkaCompanionTestResource;
import io.restassured.http.ContentType;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for OrderResource.
 * Tests order creation and Kafka message publishing.
 */
@QuarkusTest
@QuarkusTestResource(KafkaCompanionTestResource.class)
class OrderResourceTest {

    @InjectKafkaCompanion
    io.quarkus.test.kafka.KafkaCompanion companion;

    @Test
    void testCreateOrderSuccess() {
        OrderEvent order = new OrderEvent(
                "ORD-001",
                "CUST-001",
                "PROD-001",
                2,
                new BigDecimal("50.00"),
                new BigDecimal("100.00")
        );

        given()
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post("/api/orders/create")
                .then()
                .statusCode(201)
                .body("orderId", equalTo("ORD-001"))
                .body("customerId", equalTo("CUST-001"))
                .body("totalAmount", equalTo(100.0f))
                .body("status", equalTo("PENDING"));
    }

    @Test
    void testCreateOrderWithoutCustomerId() {
        OrderEvent order = new OrderEvent();
        order.setOrderId("ORD-002");
        order.setProductId("PROD-001");
        order.setQuantity(1);
        order.setPrice(new BigDecimal("50.00"));
        order.setTotalAmount(new BigDecimal("50.00"));

        given()
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post("/api/orders/create")
                .then()
                .statusCode(400)
                .body(containsString("Customer ID is required"));
    }

    @Test
    void testCreateOrderWithInvalidAmount() {
        OrderEvent order = new OrderEvent(
                "ORD-003",
                "CUST-001",
                "PROD-001",
                1,
                new BigDecimal("0.00"),
                new BigDecimal("0.00")
        );

        given()
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post("/api/orders/create")
                .then()
                .statusCode(400)
                .body(containsString("Total amount must be greater than 0"));
    }

    @Test
    void testGetOrderStatus() {
        given()
                .when()
                .get("/api/orders/ORD-001/status")
                .then()
                .statusCode(200)
                .body("orderId", equalTo("ORD-001"))
                .body("status", equalTo("PROCESSING"));
    }

    @Test
    void testOrderServiceHealth() {
        given()
                .when()
                .get("/api/orders/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("service", equalTo("order-service"));
    }

    @Test
    void testOrderEventPublishedToKafka() {
        OrderEvent order = new OrderEvent(
                "ORD-KAFKA-001",
                "CUST-KAFKA-001",
                "PROD-001",
                3,
                new BigDecimal("75.00"),
                new BigDecimal("225.00")
        );

        given()
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post("/api/orders/create")
                .then()
                .statusCode(201);

        // Verify message was published to Kafka
        List<ConsumerRecord<String, OrderEvent>> records = companion.consumeMessages()
                .fromTopics("orders", 1)
                .awaitCompletion()
                .stream()
                .toList();

        assertFalse(records.isEmpty(), "No messages found in Kafka topic");
        assertEquals("ORD-KAFKA-001", records.get(0).value().getOrderId());
    }

    @Test
    void testCreateMultipleOrders() {
        for (int i = 1; i <= 3; i++) {
            OrderEvent order = new OrderEvent(
                    "ORD-MULTI-" + i,
                    "CUST-" + i,
                    "PROD-" + i,
                    i,
                    new BigDecimal("50.00"),
                    new BigDecimal(50 * i)
            );

            given()
                    .contentType(ContentType.JSON)
                    .body(order)
                    .when()
                    .post("/api/orders/create")
                    .then()
                    .statusCode(201)
                    .body("orderId", equalTo("ORD-MULTI-" + i));
        }
    }
}