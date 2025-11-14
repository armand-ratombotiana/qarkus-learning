package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

/**
 * Tests for OpenAPI documentation
 */
@QuarkusTest
public class OpenAPITest {

    @Test
    public void testOpenAPIEndpoint() {
        given()
            .when().get("/openapi")
            .then()
            .statusCode(200)
            .body(containsString("openapi"))
            .body(containsString("User Management"));
    }

    @Test
    public void testSwaggerUI() {
        given()
            .when().get("/swagger-ui")
            .then()
            .statusCode(200);
    }
}
