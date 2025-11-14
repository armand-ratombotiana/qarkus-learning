package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

/**
 * Tests for ConfigResource
 */
@QuarkusTest
public class ConfigResourceTest {

    @Test
    public void testGetAllConfig() {
        given()
          .when().get("/api/config/all")
          .then()
             .statusCode(200)
             .body("name", is("Quarkus Configuration Demo"))
             .body("version", is("1.0.0"))
             .body("environment", notNullValue());
    }

    @Test
    public void testGetFeatures() {
        given()
          .when().get("/api/config/features")
          .then()
             .statusCode(200)
             .body("authentication", is(true))
             .body("caching", is(false))
             .body("metrics", is(true));
    }

    @Test
    public void testGetDatabaseConfig() {
        given()
          .when().get("/api/config/database")
          .then()
             .statusCode(200)
             .body("url", notNullValue())
             .body("username", notNullValue())
             .body("maxConnections", is(20));
    }

    @Test
    public void testGetEmailConfig() {
        given()
          .when().get("/api/config/email")
          .then()
             .statusCode(200)
             .body("host", is("smtp.example.com"))
             .body("port", is(587))
             .body("from", is("noreply@example.com"));
    }

    @Test
    public void testGetEnvironment() {
        given()
          .when().get("/api/config/environment")
          .then()
             .statusCode(200)
             .body("environment", notNullValue())
             .body("name", is("Quarkus Configuration Demo"));
    }
}
