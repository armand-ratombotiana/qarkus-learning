package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

/**
 * Tests for LoggingResource
 */
@QuarkusTest
public class LoggingResourceTest {

    @Test
    public void testLoggingDemo() {
        given()
          .when().get("/api/logging/demo")
          .then()
             .statusCode(200)
             .body("message", is("Logging demonstration complete"))
             .body("note", notNullValue());
    }

    @Test
    public void testParameterizedLogging() {
        given()
          .queryParam("user", "Alice")
          .queryParam("action", "login")
          .when().get("/api/logging/parameterized")
          .then()
             .statusCode(200)
             .body("user", is("Alice"))
             .body("action", is("login"))
             .body("logged", is("true"));
    }

    @Test
    public void testErrorLoggingWithoutThrow() {
        given()
          .queryParam("throw", "false")
          .when().get("/api/logging/error")
          .then()
             .statusCode(200)
             .body("status", is("success"));
    }

    @Test
    public void testErrorLoggingWithThrow() {
        given()
          .queryParam("throw", "true")
          .when().get("/api/logging/error")
          .then()
             .statusCode(500)
             .body("status", is("error"))
             .body("message", notNullValue())
             .body("logged", is("true"));
    }

    @Test
    public void testConditionalLogging() {
        given()
          .when().get("/api/logging/conditional")
          .then()
             .statusCode(200)
             .body("message", notNullValue());
    }
}
