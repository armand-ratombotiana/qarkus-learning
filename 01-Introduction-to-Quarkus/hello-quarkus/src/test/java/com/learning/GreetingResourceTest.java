package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.containsString;

/**
 * Tests for GreetingResource
 */
@QuarkusTest
public class GreetingResourceTest {

    @Test
    public void testHelloEndpoint() {
        given()
          .when().get("/hello")
          .then()
             .statusCode(200)
             .body(is("Hello from Quarkus!"));
    }

    @Test
    public void testGreetingWithName() {
        given()
          .pathParam("name", "Alice")
          .when().get("/hello/{name}")
          .then()
             .statusCode(200)
             .body(is("Hello, Alice!"));
    }

    @Test
    public void testGreetingWithQueryParams() {
        given()
          .queryParam("name", "Bob")
          .when().get("/hello/greet")
          .then()
             .statusCode(200)
             .body(is("Hello, Bob!"));
    }

    @Test
    public void testGreetingWithTitleAndName() {
        given()
          .queryParam("name", "Smith")
          .queryParam("title", "Dr.")
          .when().get("/hello/greet")
          .then()
             .statusCode(200)
             .body(is("Hello, Dr. Smith!"));
    }

    @Test
    public void testGreetingWithDefaultName() {
        given()
          .when().get("/hello/greet")
          .then()
             .statusCode(200)
             .body(is("Hello, Guest!"));
    }
}
