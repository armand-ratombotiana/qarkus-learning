package com.learning.resource;

import io.quarkus.test.junit5.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for PublicResource.
 * Tests public endpoints that don't require authentication.
 */
@QuarkusTest
class PublicResourceTest {

    @Test
    void testGetPublicInfo() {
        given()
                .when()
                .get("/api/public/info")
                .then()
                .statusCode(200)
                .body("name", equalTo("Secure API with JWT"))
                .body("version", equalTo("1.0.0"))
                .body("authentication", equalTo("JWT Bearer Token"));
    }

    @Test
    void testGetPublicEndpoints() {
        given()
                .when()
                .get("/api/public/endpoints")
                .then()
                .statusCode(200)
                .body("public", notNullValue())
                .body("protected", notNullValue())
                .body("public[0].method", equalTo("GET"))
                .body("public[0].path", equalTo("/api/public/info"));
    }

    @Test
    void testPublicServiceHealth() {
        given()
                .when()
                .get("/api/public/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("service", equalTo("public-service"));
    }
}