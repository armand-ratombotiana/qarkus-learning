package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

/**
 * Tests for JsonGreetingResource
 */
@QuarkusTest
public class JsonGreetingResourceTest {

    @Test
    public void testJsonGreeting() {
        given()
          .when().get("/api/greetings")
          .then()
             .statusCode(200)
             .contentType(ContentType.JSON)
             .body("message", is("Hello from Quarkus!"))
             .body("timestamp", notNullValue());
    }

    @Test
    public void testJsonGreetingWithName() {
        given()
          .pathParam("name", "Charlie")
          .when().get("/api/greetings/{name}")
          .then()
             .statusCode(200)
             .contentType(ContentType.JSON)
             .body("message", is("Hello, Charlie!"))
             .body("timestamp", notNullValue());
    }

    @Test
    public void testEchoGreeting() {
        Greeting input = new Greeting("Test Message");

        given()
          .contentType(ContentType.JSON)
          .body(input)
          .when().post("/api/greetings")
          .then()
             .statusCode(200)
             .contentType(ContentType.JSON)
             .body("message", is("Echo: Test Message"))
             .body("timestamp", notNullValue());
    }
}
