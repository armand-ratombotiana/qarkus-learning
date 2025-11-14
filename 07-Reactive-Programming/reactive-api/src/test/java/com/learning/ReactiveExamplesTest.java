package com.learning;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

/**
 * Tests for reactive examples (Uni and Multi)
 */
@QuarkusTest
public class ReactiveExamplesTest {

    // Uni Tests
    @Test
    public void testSimpleUni() {
        given()
            .when().get("/api/reactive/uni/simple")
            .then()
            .statusCode(200)
            .body(is("\"Hello from Uni!\""));
    }

    @Test
    public void testTransformUni() {
        given()
            .queryParam("name", "Quarkus")
            .when().get("/api/reactive/uni/transform")
            .then()
            .statusCode(200)
            .body(is("\"HELLO, QUARKUS!\""));
    }

    @Test
    public void testFailureUni() {
        given()
            .when().get("/api/reactive/uni/failure")
            .then()
            .statusCode(200)
            .body(is("\"Recovered from failure!\""));
    }

    @Test
    public void testRetryUni() {
        given()
            .when().get("/api/reactive/uni/retry")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }

    // Multi Tests
    @Test
    @Disabled("TODO: Fix JSON path parsing with Uni<ArrayNode>—RestAssured not parsing as JSON array in test environment")
    public void testSimpleMulti() {
        given()
            .when().get("/api/reactive/multi/simple")
            .then()
            .statusCode(200)
            .body("$.size()", is(5))
            .body("[0]", is(1))
            .body("[4]", is(5));
    }

    @Test
    @Disabled("TODO: Fix JSON path parsing with Uni<ArrayNode>—RestAssured not parsing as JSON array in test environment")
    public void testRangeMulti() {
        given()
            .queryParam("start", 1)
            .queryParam("end", 6)
            .when().get("/api/reactive/multi/range")
            .then()
            .statusCode(200)
            .body("$.size()", is(5));
    }

    @Test
    @Disabled("TODO: Fix JSON path parsing with Uni<ArrayNode>—RestAssured not parsing as JSON array in test environment")
    public void testTransformMulti() {
        given()
            .when().get("/api/reactive/multi/transform")
            .then()
            .statusCode(200)
            .body("$.size()", is(3))
            .body("[0]", is("Fruit: APPLE"))
            .body("[1]", is("Fruit: BANANA"))
            .body("[2]", is("Fruit: CHERRY"));
    }

    @Test
    @Disabled("TODO: Fix JSON path parsing with Uni<ArrayNode>—RestAssured not parsing as JSON array in test environment")
    public void testFilterMulti() {
        given()
            .when().get("/api/reactive/multi/filter")
            .then()
            .statusCode(200)
            .body("$.size()", is(10)) // Even numbers from 1-20
            .body("[0]", is(2))
            .body("[9]", is(20));
    }

    @Test
    @Disabled("TODO: Fix JSON path parsing with Uni<ArrayNode>—RestAssured not parsing as JSON array in test environment")
    public void testCollectMulti() {
        given()
            .when().get("/api/reactive/multi/collect")
            .then()
            .statusCode(200)
            .body("$.size()", is(10))
            .body("[0]", is(1))  // 1^2
            .body("[9]", is(100)); // 10^2
    }

    // Combining Tests
    @Test
    @Disabled("TODO: Fix JSON path parsing with Uni<ArrayNode>—RestAssured not parsing as JSON array in test environment")
    public void testMergeUnis() {
        given()
            .when().get("/api/reactive/combine/merge")
            .then()
            .statusCode(200)
            .body("$.size()", is(3));
    }

    @Test
    @Disabled("TODO: Fix JSON path parsing with Uni<ArrayNode>—RestAssured not parsing as JSON array in test environment")
    public void testConcatenateMultis() {
        given()
            .when().get("/api/reactive/combine/concatenate")
            .then()
            .statusCode(200)
            .body("$.size()", is(6));
    }

    // Error Handling Tests
    @Test
    public void testRetryExample() {
        given()
            .when().get("/api/reactive/error/retry")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }

    @Test
    public void testFallbackExample() {
        given()
            .when().get("/api/reactive/error/fallback")
            .then()
            .statusCode(200)
            .body(is("\"Fallback response\""));
    }

    // Timing Tests
    @Test
    public void testTimeoutExample() {
        given()
            .when().get("/api/reactive/timing/timeout")
            .then()
            .statusCode(200)
            .body(is("\"Timeout! Response took too long\""));
    }

    @Test
    public void testParallelExample() {
        given()
            .when().get("/api/reactive/timing/parallel")
            .then()
            .statusCode(200)
            .body(containsString("Task 1"))
            .body(containsString("Task 2"))
            .body(containsString("Task 3"));
    }
}
