package com.learning.resource;

import io.quarkus.test.junit5.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.security.jwt.Claim;
import io.quarkus.test.security.jwt.JwtSecurity;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for UserResource.
 * Tests user endpoints that require authentication.
 */
@QuarkusTest
class UserResourceTest {

    @Test
    @TestSecurity(user = "testuser", roles = "USER")
    void testGetUserProfile() {
        given()
                .when()
                .get("/api/user/profile")
                .then()
                .statusCode(200)
                .body("username", equalTo("testuser"))
                .body("authenticated", equalTo(true));
    }

    @Test
    @TestSecurity(user = "admin", roles = {"ADMIN", "USER"})
    void testGetUserProfileAsAdmin() {
        given()
                .when()
                .get("/api/user/profile")
                .then()
                .statusCode(200)
                .body("username", equalTo("admin"))
                .body("authenticated", equalTo(true));
    }

    @Test
    @TestSecurity(user = "testuser", roles = "USER")
    void testGetUserRoles() {
        given()
                .when()
                .get("/api/user/roles")
                .then()
                .statusCode(200)
                .body("username", equalTo("testuser"))
                .body("roles", notNullValue());
    }

    @Test
    void testGetUserProfileWithoutAuthentication() {
        given()
                .when()
                .get("/api/user/profile")
                .then()
                .statusCode(401);
    }

    @Test
    void testGetUserRolesWithoutAuthentication() {
        given()
                .when()
                .get("/api/user/roles")
                .then()
                .statusCode(401);
    }

    @Test
    @TestSecurity(user = "testuser", roles = "USER")
    void testUserServiceHealth() {
        given()
                .when()
                .get("/api/user/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("service", equalTo("user-service"));
    }
}