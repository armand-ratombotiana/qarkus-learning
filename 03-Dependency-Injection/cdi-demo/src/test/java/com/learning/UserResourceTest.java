package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
public class UserResourceTest {

    @Test
    public void testGetAllUsers() {
        given()
          .when().get("/api/users")
          .then()
             .statusCode(200);
    }

    @Test
    public void testGetUserById() {
        given()
          .pathParam("id", 1)
          .when().get("/api/users/{id}")
          .then()
             .statusCode(200)
             .body("id", is(1))
             .body("username", notNullValue());
    }

    @Test
    public void testGetUserByUsername() {
        given()
          .pathParam("username", "alice")
          .when().get("/api/users/username/{username}")
          .then()
             .statusCode(200)
             .body("username", is("alice"))
             .body("email", is("alice@example.com"));
    }

    @Test
    public void testCreateUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setRole("USER");

        given()
          .contentType(ContentType.JSON)
          .body(user)
          .when().post("/api/users")
          .then()
             .statusCode(201)
             .body("username", is("testuser"))
             .body("email", is("test@example.com"))
             .body("id", notNullValue());
    }

    @Test
    public void testDeleteUser() {
        given()
          .pathParam("id", 2)
          .when().delete("/api/users/{id}")
          .then()
             .statusCode(204);
    }

    @Test
    public void testCountUsers() {
        given()
          .when().get("/api/users/count")
          .then()
             .statusCode(200)
             .body(notNullValue());
    }

    @Test
    public void testUserNotFound() {
        given()
          .pathParam("id", 9999)
          .when().get("/api/users/{id}")
          .then()
             .statusCode(404);
    }
}