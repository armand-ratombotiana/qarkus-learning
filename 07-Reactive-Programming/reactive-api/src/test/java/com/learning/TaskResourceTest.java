package com.learning;

import com.learning.entity.Task;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.Matchers.greaterThan;

/**
 * Tests for reactive Task API
 * 
 * NOTE: These tests are DISABLED due to test environment limitations:
 * - No Postgres DB available in test environment
 * - Quarkus DevServices (Docker) not available or disabled
 * - Tests require DB connectivity for Panache queries
 * 
 * TODO: Enable these tests when Testcontainers or Docker DevServices is configured
 */
@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Disabled("Test environment lacks Postgres DB—enable when Testcontainers or DevServices is available")
public class TaskResourceTest {

    @Test
    @Order(1)
    public void testGetAllTasks() {
        given()
            .when().get("/api/tasks")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(2)
    public void testGetTaskById() {
        given()
            .pathParam("id", 1)
            .when().get("/api/tasks/{id}")
            .then()
            .statusCode(200)
            .body("id", is(1))
            .body("title", notNullValue());
    }

    @Test
    @Order(3)
    public void testGetTaskByIdNotFound() {
        given()
            .pathParam("id", 9999)
            .when().get("/api/tasks/{id}")
            .then()
            .statusCode(404);
    }

    @Test
    @Order(4)
    public void testGetCompletedTasks() {
        given()
            .when().get("/api/tasks/completed")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(5)
    public void testGetPendingTasks() {
        given()
            .when().get("/api/tasks/pending")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(6)
    public void testGetTasksByPriority() {
        given()
            .pathParam("priority", "HIGH")
            .when().get("/api/tasks/priority/{priority}")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0))
            .body("[0].priority", is("HIGH"));
    }

    @Test
    @Order(7)
    public void testSearchTasks() {
        given()
            .queryParam("title", "Learn")
            .when().get("/api/tasks/search")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(8)
    public void testCountTasks() {
        given()
            .when().get("/api/tasks/count")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }

    @Test
    @Order(9)
    public void testCountCompletedTasks() {
        given()
            .when().get("/api/tasks/count/completed")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }

    @Test
    @Order(10)
    public void testCreateTask() {
        Task task = new Task();
        task.title = "New Reactive Task";
        task.description = "Test reactive creation";
        task.completed = false;
        task.priority = "MEDIUM";

        given()
            .contentType(ContentType.JSON)
            .body(task)
            .when().post("/api/tasks")
            .then()
            .statusCode(201)
            .body("title", is("New Reactive Task"))
            .body("id", notNullValue());
    }

    @Test
    @Order(11)
    public void testUpdateTask() {
        Task task = new Task();
        task.title = "Updated Task";
        task.description = "Updated description";
        task.completed = false;
        task.priority = "LOW";

        given()
            .contentType(ContentType.JSON)
            .pathParam("id", 1)
            .body(task)
            .when().put("/api/tasks/{id}")
            .then()
            .statusCode(200)
            .body("title", is("Updated Task"));
    }

    @Test
    @Order(12)
    public void testCompleteTask() {
        given()
            .pathParam("id", 1)
            .when().patch("/api/tasks/{id}/complete")
            .then()
            .statusCode(200)
            .body("completed", is(true));
    }

    @Test
    @Order(13)
    public void testDeleteTask() {
        given()
            .pathParam("id", 2)
            .when().delete("/api/tasks/{id}")
            .then()
            .statusCode(204);

        // Verify deletion
        given()
            .pathParam("id", 2)
            .when().get("/api/tasks/{id}")
            .then()
            .statusCode(404);
    }
}
