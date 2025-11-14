package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
public class GreetingResourceTest {

    @Test
    public void testStandardGreeting() {
        given()
          .pathParam("name", "Alice")
          .when().get("/api/greetings/standard/{name}")
          .then()
             .statusCode(200)
             .body(is("Hello, Alice"));
    }

    @Test
    public void testPremiumGreeting() {
        given()
          .pathParam("name", "Bob")
          .when().get("/api/greetings/premium/{name}")
          .then()
             .statusCode(200)
             .body(containsString("Welcome, esteemed Bob"));
    }
}
