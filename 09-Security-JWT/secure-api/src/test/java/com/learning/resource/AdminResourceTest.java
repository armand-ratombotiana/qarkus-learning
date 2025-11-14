package com.learning.resource;

import io.quarkus.test.junit5.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for AdminResource.
 * Tests admin endpoints that require ADMIN role.
 */
@QuarkusTest
class AdminResourceTest {

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN", "USER"})
    void testGetAllUsers() {
        given()
                .when()
                .get("/api/admin/users")
                .then()
                .statusCode(200)
                .body("users", notNullValue())
                .body("requestedBy", equalTo("admin"));
    }

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN", "USER"})
    void testGetStats() {
        given()
                .when()
                .get("/api/admin/stats")
                .then()
                .statusCode(200)
                .body("totalUsers", equalTo(2))
                .body("requestedBy", equalTo("admin"));
    }

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN", "USER"})
    void testGetAuditLogs() {
        given()
                .when()
                .get("/api/admin/audit-logs")
                .then()
                .statusCode(200)
                .body("logs", notNullValue())
                .body("requestedBy", equalTo("admin"));
    }

    @Test
    @TestSecurity(user = "regularuser", roles = "USER")
    void testGetAllUsersWithoutAdminRole() {
        given()
                .when()
                .get("/api/admin/users")
                .then()
                .statusCode(403);
    }

    @Test
    @TestSecurity(user = "regularuser", roles = "USER")
    void testGetStatsWithoutAdminRole() {
        given()
                .when()
                .get("/api/admin/stats")
                .then()
                .statusCode(403);
    }

    @Test
    @TestSecurity(user = "regularuser", roles = "USER")
    void testGetAuditLogsWithoutAdminRole() {
        given()
                .when()
                .get("/api/admin/audit-logs")
                .then()
                .statusCode(403);
    }

    @Test
    void testGetAllUsersWithoutAuthentication() {
        given()
                .when()
                .get("/api/admin/users")
                .then()
                .statusCode(401);
    }

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN", "USER"})
    void testAdminServiceHealth() {
        given()
                .when()
                .get("/api/admin/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("service", equalTo("admin-service"));
    }
}