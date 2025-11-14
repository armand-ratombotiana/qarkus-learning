package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Tests for NotificationResource.
 */
@QuarkusTest
class NotificationResourceTest {

    @Test
    void testBroadcastNotification() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "title", "Test Notification",
                        "message", "This is a test",
                        "type", "INFO"
                ))
                .when().post("/api/notifications/broadcast")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("status", equalTo("success"))
                .body("notificationId", notNullValue());
    }

    @Test
    void testSendToUser() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "title", "User Notification",
                        "message", "Personal message",
                        "type", "SUCCESS"
                ))
                .when().post("/api/notifications/send/user123")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("status", equalTo("success"))
                .body("message", containsString("user123"))
                .body("notificationId", notNullValue());
    }

    @Test
    void testBroadcastWithInvalidType() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of(
                        "title", "Test",
                        "message", "Test",
                        "type", "INVALID_TYPE"
                ))
                .when().post("/api/notifications/broadcast")
                .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", containsString("Invalid notification type"));
    }

    @Test
    void testGetStats() {
        given()
                .when().get("/api/notifications/stats")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("activeSubscriptions", greaterThanOrEqualTo(0));
    }

    @Test
    void testCheckSubscription() {
        given()
                .when().get("/api/notifications/subscription/user123")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("userId", equalTo("user123"))
                .body("subscribed", notNullValue());
    }

    @Test
    void testNotificationTypes() {
        String[] types = {"INFO", "SUCCESS", "WARNING", "ERROR", "ALERT"};

        for (String type : types) {
            given()
                    .contentType(ContentType.JSON)
                    .body(Map.of(
                            "title", "Test",
                            "message", "Test " + type,
                            "type", type
                    ))
                    .when().post("/api/notifications/broadcast")
                    .then()
                    .statusCode(200)
                    .body("status", equalTo("success"));
        }
    }
}
