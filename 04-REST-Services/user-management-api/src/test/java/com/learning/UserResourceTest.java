package com.learning;

import com.learning.dto.UserCreateRequest;
import com.learning.dto.UserUpdateRequest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.Matchers.greaterThan;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserResourceTest {

    @Test
    @Order(1)
    public void testCreateUser() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("testuser");
        request.setEmail("test@example.com");
        request.setFirstName("Test");
        request.setLastName("User");
        request.setAge(25);
        request.setRole("USER");

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when().post("/api/users")
            .then()
            .statusCode(201)
            .body("username", is("testuser"))
            .body("email", is("test@example.com"))
            .body("firstName", is("Test"))
            .body("lastName", is("User"))
            .body("age", is(25))
            .body("role", is("USER"))
            .body("status", is("ACTIVE"))
            .body("id", notNullValue())
            .body("createdAt", notNullValue());
    }

    @Test
    @Order(2)
    public void testCreateUserValidationFails() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("ab"); // Too short
        request.setEmail("invalid-email"); // Invalid format
        request.setFirstName(""); // Blank
        request.setLastName("User");
        request.setAge(15); // Too young
        request.setRole("INVALID_ROLE"); // Invalid role

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when().post("/api/users")
            .then()
            .statusCode(400);
    }

    @Test
    @Order(3)
    public void testCreateDuplicateUsername() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername("alice"); // Already exists
        request.setEmail("newalice@example.com");
        request.setFirstName("Alice");
        request.setLastName("Duplicate");
        request.setAge(30);
        request.setRole("USER");

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when().post("/api/users")
            .then()
            .statusCode(409)
            .body("status", is(409))
            .body("error", is("Conflict"))
            .body("message", containsString("username"));
    }

    @Test
    @Order(4)
    public void testGetUserById() {
        given()
            .pathParam("id", 1)
            .when().get("/api/users/{id}")
            .then()
            .statusCode(200)
            .body("id", is(1))
            .body("username", is("alice"))
            .body("email", is("alice@example.com"))
            .body("firstName", is("Alice"))
            .body("lastName", is("Smith"));
    }

    @Test
    @Order(5)
    public void testGetUserByIdNotFound() {
        given()
            .pathParam("id", 9999)
            .when().get("/api/users/{id}")
            .then()
            .statusCode(404)
            .body("status", is(404))
            .body("error", is("Not Found"))
            .body("message", containsString("9999"));
    }

    @Test
    @Order(6)
    public void testGetUserByUsername() {
        given()
            .pathParam("username", "bob")
            .when().get("/api/users/username/{username}")
            .then()
            .statusCode(200)
            .body("username", is("bob"))
            .body("email", is("bob@example.com"))
            .body("role", is("ADMIN"));
    }

    @Test
    @Order(7)
    public void testGetUserByUsernameNotFound() {
        given()
            .pathParam("username", "nonexistent")
            .when().get("/api/users/username/{username}")
            .then()
            .statusCode(404)
            .body("status", is(404))
            .body("message", containsString("nonexistent"));
    }

    @Test
    @Order(8)
    public void testGetAllUsers() {
        given()
            .when().get("/api/users")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(9)
    public void testGetAllUsersPaginated() {
        given()
            .queryParam("page", 0)
            .queryParam("size", 2)
            .when().get("/api/users")
            .then()
            .statusCode(200)
            .body("page", is(0))
            .body("pageSize", is(2))
            .body("data.size()", is(2))
            .body("totalElements", greaterThan(0))
            .body("totalPages", greaterThan(0));
    }

    @Test
    @Order(10)
    public void testGetUsersByRole() {
        given()
            .queryParam("role", "ADMIN")
            .when().get("/api/users")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0))
            .body("[0].role", is("ADMIN"));
    }

    @Test
    @Order(11)
    public void testGetUsersByStatus() {
        given()
            .queryParam("status", "ACTIVE")
            .when().get("/api/users")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(12)
    public void testSearchUsersByName() {
        given()
            .queryParam("name", "Alice")
            .when().get("/api/users")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0))
            .body("[0].firstName", containsString("Alice"));
    }

    @Test
    @Order(13)
    public void testUpdateUser() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setFirstName("UpdatedAlice");
        request.setAge(29);

        given()
            .contentType(ContentType.JSON)
            .pathParam("id", 1)
            .body(request)
            .when().put("/api/users/{id}")
            .then()
            .statusCode(200)
            .body("id", is(1))
            .body("firstName", is("UpdatedAlice"))
            .body("age", is(29))
            .body("username", is("alice")) // Unchanged
            .body("updatedAt", notNullValue());
    }

    @Test
    @Order(14)
    public void testUpdateUserNotFound() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setFirstName("Test");

        given()
            .contentType(ContentType.JSON)
            .pathParam("id", 9999)
            .body(request)
            .when().put("/api/users/{id}")
            .then()
            .statusCode(404)
            .body("status", is(404))
            .body("message", containsString("9999"));
    }

    @Test
    @Order(15)
    public void testUpdateUserValidationFails() {
        UserUpdateRequest request = new UserUpdateRequest();
        request.setAge(10); // Too young
        request.setRole("INVALID"); // Invalid role

        given()
            .contentType(ContentType.JSON)
            .pathParam("id", 1)
            .body(request)
            .when().put("/api/users/{id}")
            .then()
            .statusCode(400);
    }

    @Test
    @Order(16)
    public void testCountUsers() {
        given()
            .when().get("/api/users/count")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }

    @Test
    @Order(17)
    public void testDeleteUser() {
        given()
            .pathParam("id", 2)
            .when().delete("/api/users/{id}")
            .then()
            .statusCode(204);

        // Verify deletion
        given()
            .pathParam("id", 2)
            .when().get("/api/users/{id}")
            .then()
            .statusCode(404);
    }

    @Test
    @Order(18)
    public void testDeleteUserNotFound() {
        given()
            .pathParam("id", 9999)
            .when().delete("/api/users/{id}")
            .then()
            .statusCode(404)
            .body("status", is(404))
            .body("message", containsString("9999"));
    }
}