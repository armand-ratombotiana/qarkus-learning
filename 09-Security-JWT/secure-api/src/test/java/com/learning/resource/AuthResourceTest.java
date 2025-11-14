package com.learning.resource;

import com.learning.model.LoginRequest;
import io.quarkus.test.junit5.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for AuthResource.
 * Tests authentication and JWT token generation.
 */
@QuarkusTest
class AuthResourceTest {

    @Test
    void testLoginSuccess() {
        LoginRequest loginRequest = new LoginRequest("admin", "admin");

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("access_token", notNullValue())
                .body("token_type", equalTo("Bearer"))
                .body("expires_in", equalTo(3600))
                .body("user", equalTo("admin"));
    }

    @Test
    void testLoginWithUserCredentials() {
        LoginRequest loginRequest = new LoginRequest("user", "user");

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("access_token", notNullValue())
                .body("token_type", equalTo("Bearer"))
                .body("user", equalTo("user"));
    }

    @Test
    void testLoginWithoutUsername() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setPassword("admin");

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(400)
                .body(containsString("Username is required"));
    }

    @Test
    void testLoginWithoutPassword() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(400)
                .body(containsString("Password is required"));
    }

    @Test
    void testLoginWithInvalidCredentials() {
        LoginRequest loginRequest = new LoginRequest("admin", "wrongpassword");

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(401)
                .body(containsString("Invalid username or password"));
    }

    @Test
    void testLoginWithInvalidUsername() {
        LoginRequest loginRequest = new LoginRequest("invaliduser", "password");

        given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(401)
                .body(containsString("Invalid username or password"));
    }

    @Test
    void testAuthServiceHealth() {
        given()
                .when()
                .get("/api/auth/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("service", equalTo("auth-service"));
    }

    @Test
    void testTokenFormatIsValid() {
        LoginRequest loginRequest = new LoginRequest("admin", "admin");

        String token = given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("access_token");

        // JWT tokens have 3 parts separated by dots
        String[] parts = token.split("\\.");
        assert parts.length == 3 : "Invalid JWT token format";
    }
}