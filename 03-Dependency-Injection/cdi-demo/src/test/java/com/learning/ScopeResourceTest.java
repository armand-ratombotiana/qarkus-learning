package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
public class ScopeResourceTest {

    @Test
    public void testRequestScope() {
        String requestId1 = given()
          .when().get("/api/scope/request")
          .then()
             .statusCode(200)
             .body("requestId", notNullValue())
             .body("scope", is("REQUEST_SCOPED"))
             .extract().path("requestId");

        // Second request should have different requestId
        String requestId2 = given()
          .when().get("/api/scope/request")
          .then()
             .statusCode(200)
             .body("requestId", notNullValue())
             .extract().path("requestId");

        // Verify different instances
        assert !requestId1.equals(requestId2) : "RequestScoped should create new instance per request";
    }
}
