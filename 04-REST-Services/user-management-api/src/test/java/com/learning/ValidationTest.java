package com.learning;

import com.learning.dto.UserCreateRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

/**
 * Comprehensive validation tests
 */
@QuarkusTest
public class ValidationTest {

    @Test
    public void testUsernameValidation() {
        UserCreateRequest request = createValidRequest();
        request.setUsername("a"); // Too short

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when().post("/api/users")
            .then()
            .statusCode(400);
    }

    @Test
    public void testEmailValidation() {
        UserCreateRequest request = createValidRequest();
        request.setEmail("not-an-email");

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when().post("/api/users")
            .then()
            .statusCode(400);
    }

    @Test
    public void testAgeValidation() {
        UserCreateRequest request = createValidRequest();
        request.setAge(5); // Too young

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when().post("/api/users")
            .then()
            .statusCode(400);
    }

    @Test
    public void testRoleValidation() {
        UserCreateRequest request = createValidRequest();
        request.setRole("SUPERUSER"); // Invalid

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when().post("/api/users")
            .then()
            .statusCode(400);
    }

    @Test
    public void testBlankFieldsValidation() {
        UserCreateRequest request = new UserCreateRequest();
        // All fields blank/null

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when().post("/api/users")
            .then()
            .statusCode(400);
    }

    private UserCreateRequest createValidRequest() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("validuser");
        request.setEmail("valid@example.com");
        request.setFirstName("Valid");
        request.setLastName("User");
        request.setAge(25);
        request.setRole("USER");
        return request;
    }
}