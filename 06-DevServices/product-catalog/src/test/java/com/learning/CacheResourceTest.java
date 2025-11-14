package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

/**
 * Tests demonstrating Redis DevServices
 */
@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CacheResourceTest {

    @Test
    @Order(1)
    public void testSetCache() {
        given()
            .contentType(ContentType.TEXT_PLAIN)
            .pathParam("key", "test-key")
            .queryParam("ttl", 300)
            .body("test-value")
            .when().post("/api/cache/{key}")
            .then()
            .statusCode(200)
            .body("message", is("Cache set successfully"))
            .body("key", is("test-key"));
    }

    @Test
    @Order(2)
    public void testGetCache() {
        given()
            .pathParam("key", "test-key")
            .when().get("/api/cache/{key}")
            .then()
            .statusCode(200)
            .body("key", is("test-key"))
            .body("value", is("test-value"));
    }

    @Test
    @Order(3)
    public void testCacheExists() {
        given()
            .pathParam("key", "test-key")
            .when().head("/api/cache/{key}")
            .then()
            .statusCode(200);
    }

    @Test
    @Order(4)
    public void testCacheNotExists() {
        given()
            .pathParam("key", "non-existent-key")
            .when().head("/api/cache/{key}")
            .then()
            .statusCode(404);
    }

    @Test
    @Order(5)
    public void testGetCacheNotFound() {
        given()
            .pathParam("key", "non-existent")
            .when().get("/api/cache/{key}")
            .then()
            .statusCode(404)
            .body("message", is("Key not found in cache"));
    }

    @Test
    @Order(6)
    public void testIncrementCache() {
        given()
            .pathParam("key", "counter")
            .when().post("/api/cache/{key}/increment")
            .then()
            .statusCode(200)
            .body("key", is("counter"))
            .body("value", is(1));

        given()
            .pathParam("key", "counter")
            .when().post("/api/cache/{key}/increment")
            .then()
            .statusCode(200)
            .body("value", is(2));
    }

    @Test
    @Order(7)
    public void testDecrementCache() {
        given()
            .pathParam("key", "counter")
            .when().post("/api/cache/{key}/decrement")
            .then()
            .statusCode(200)
            .body("key", is("counter"))
            .body("value", is(1));
    }

    @Test
    @Order(8)
    public void testGetProductStats() {
        given()
            .when().get("/api/cache/stats/products")
            .then()
            .statusCode(200)
            .body("created", notNullValue())
            .body("deleted", notNullValue());
    }

    @Test
    @Order(9)
    public void testDeleteCache() {
        given()
            .pathParam("key", "test-key")
            .when().delete("/api/cache/{key}")
            .then()
            .statusCode(200)
            .body("message", is("Cache deleted successfully"));

        // Verify deletion
        given()
            .pathParam("key", "test-key")
            .when().get("/api/cache/{key}")
            .then()
            .statusCode(404);
    }
}
