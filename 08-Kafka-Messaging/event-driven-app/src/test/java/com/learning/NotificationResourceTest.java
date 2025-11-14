package com.learning;

import com.learning.model.NotificationEvent;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit5.QuarkusTest;
import io.quarkus.test.kafka.InjectKafkaCompanion;
import io.quarkus.test.kafka.KafkaCompanionTestResource;
import io.restassured.http.ContentType;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for NotificationResource.
 * Tests notification sending and Kafka message publishing.
 */
@QuarkusTest
@QuarkusTestResource(KafkaCompanionTestResource.class)
class NotificationResourceTest {

    @InjectKafkaCompanion
    io.quarkus.test.kafka.KafkaCompanion companion;

    @Test
    void testSendNotificationSuccess() {
        NotificationEvent notification = new NotificationEvent(
                "NOTIF-001",
                "ORD-001",
                "CUST-001",
                "customer@example.com",
                "Your order has been confirmed",
                "ORDER_CONFIRMATION"
        );

        given()
                .contentType(ContentType.JSON)
                .body(notification)
                .when()
                .post("/api/notifications/send")
                .then()
                .statusCode(201)
                .body("notificationId", equalTo("NOTIF-001"))
                .body("customerId", equalTo("CUST-001"))
                .body("notificationType", equalTo("ORDER_CONFIRMATION"))
                .body("status", equalTo("PENDING"));
    }

    @Test
    void testSendNotificationWithoutCustomerId() {
        NotificationEvent notification = new NotificationEvent();
        notification.setNotificationId("NOTIF-002");
        notification.setOrderId("ORD-001");
        notification.setCustomerEmail("customer@example.com");
        notification.setMessage("Test message");
        notification.setNotificationType("TEST");

        given()
                .contentType(ContentType.JSON)
                .body(notification)
                .when()
                .post("/api/notifications/send")
                .then()
                .statusCode(400)
                .body(containsString("Customer ID is required"));
    }

    @Test
    void testSendNotificationWithoutMessage() {
        NotificationEvent notification = new NotificationEvent();
        notification.setNotificationId("NOTIF-003");
        notification.setOrderId("ORD-001");
        notification.setCustomerId("CUST-001");
        notification.setCustomerEmail("customer@example.com");
        notification.setNotificationType("TEST");

        given()
                .contentType(ContentType.JSON)
                .body(notification)
                .when()
                .post("/api/notifications/send")
                .then()
                .statusCode(400)
                .body(containsString("Message is required"));
    }

    @Test
    void testGetNotificationStatus() {
        given()
                .when()
                .get("/api/notifications/NOTIF-001/status")
                .then()
                .statusCode(200)
                .body("notificationId", equalTo("NOTIF-001"))
                .body("status", equalTo("SENT"));
    }

    @Test
    void testNotificationServiceHealth() {
        given()
                .when()
                .get("/api/notifications/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("service", equalTo("notification-service"));
    }

    @Test
    void testNotificationEventPublishedToKafka() {
        NotificationEvent notification = new NotificationEvent(
                "NOTIF-KAFKA-001",
                "ORD-KAFKA-001",
                "CUST-KAFKA-001",
                "customer@example.com",
                "Your order has been shipped",
                "ORDER_SHIPPED"
        );

        given()
                .contentType(ContentType.JSON)
                .body(notification)
                .when()
                .post("/api/notifications/send")
                .then()
                .statusCode(201);

        // Verify message was published to Kafka
        List<ConsumerRecord<String, NotificationEvent>> records = companion.consumeMessages()
                .fromTopics("notifications", 1)
                .awaitCompletion()
                .stream()
                .toList();

        assertFalse(records.isEmpty(), "No messages found in Kafka topic");
        assertEquals("NOTIF-KAFKA-001", records.get(0).value().getNotificationId());
    }

    @Test
    void testSendMultipleNotifications() {
        for (int i = 1; i <= 3; i++) {
            NotificationEvent notification = new NotificationEvent(
                    "NOTIF-MULTI-" + i,
                    "ORD-" + i,
                    "CUST-" + i,
                    "customer" + i + "@example.com",
                    "Notification message " + i,
                    "TYPE_" + i
            );

            given()
                    .contentType(ContentType.JSON)
                    .body(notification)
                    .when()
                    .post("/api/notifications/send")
                    .then()
                    .statusCode(201)
                    .body("notificationId", equalTo("NOTIF-MULTI-" + i));
        }
    }
}