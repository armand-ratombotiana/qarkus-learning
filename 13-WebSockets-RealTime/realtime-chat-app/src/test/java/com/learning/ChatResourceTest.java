package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Tests for ChatResource.
 */
@QuarkusTest
class ChatResourceTest {

    @Test
    void testGetRooms() {
        given()
                .when().get("/api/chat/rooms")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("rooms", notNullValue())
                .body("totalRooms", greaterThanOrEqualTo(0));
    }

    @Test
    void testGetStatistics() {
        given()
                .when().get("/api/chat/stats")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("totalConnections", greaterThanOrEqualTo(0))
                .body("totalRooms", greaterThanOrEqualTo(0));
    }

    @Test
    void testGetConnectionCount() {
        given()
                .when().get("/api/chat/connections/count")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("totalConnections", greaterThanOrEqualTo(0));
    }

    @Test
    void testRoomExists() {
        given()
                .when().get("/api/chat/rooms/test-room/exists")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("room", equalTo("test-room"))
                .body("exists", notNullValue());
    }

    @Test
    void testGetRoomDetailsNotFound() {
        given()
                .when().get("/api/chat/rooms/nonexistent-room")
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("error", containsString("Room not found"));
    }

    @Test
    void testHealthCheck() {
        given()
                .when().get("/api/chat/health")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("status", equalTo("UP"))
                .body("service", equalTo("chat"));
    }
}
