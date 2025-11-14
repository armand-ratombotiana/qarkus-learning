package com.learning.resource;

import io.quarkus.test.junit5.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for CloudNativeResource.
 */
@QuarkusTest
class CloudNativeResourceTest {

    @Test
    void testGetInfo() {
        given()
                .when()
                .get("/api/info")
                .then()
                .statusCode(200)
                .body("name", equalTo("Cloud Native App"))
                .body("version", equalTo("1.0.0"))
                .body("environment", notNullValue())
                .body("timestamp", notNullValue())
                .body("hostname", notNullValue());
    }

    @Test
    void testGetVersion() {
        given()
                .when()
                .get("/api/version")
                .then()
                .statusCode(200)
                .body("version", equalTo("1.0.0"))
                .body("buildTime", notNullValue())
                .body("gitCommit", notNullValue());
    }

    @Test
    void testGetSystemInfo() {
        given()
                .when()
                .get("/api/system")
                .then()
                .statusCode(200)
                .body("javaVersion", notNullValue())
                .body("osName", notNullValue())
                .body("osVersion", notNullValue())
                .body("processors", greaterThan(0))
                .body("totalMemory", greaterThan(0))
                .body("freeMemory", greaterThan(0))
                .body("usedMemory", greaterThan(0))
                .body("memoryUsagePercent", greaterThanOrEqualTo(0));
    }

    @Test
    void testGetEnvironmentInfo() {
        given()
                .when()
                .get("/api/environment")
                .then()
                .statusCode(200)
                .body("environment", notNullValue())
                .body("profile", notNullValue())
                .body("timezone", notNullValue())
                .body("locale", notNullValue());
    }

    @Test
    void testHealthLive() {
        given()
                .when()
                .get("/q/health/live")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }

    @Test
    void testHealthReady() {
        given()
                .when()
                .get("/q/health/ready")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }

    @Test
    void testMetrics() {
        given()
                .when()
                .get("/q/metrics")
                .then()
                .statusCode(200)
                .body(containsString("jvm_"));
    }
}