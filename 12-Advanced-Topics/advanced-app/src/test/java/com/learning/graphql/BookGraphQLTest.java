package com.learning.graphql;

import io.quarkus.test.junit5.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for BookGraphQL API.
 */
@QuarkusTest
class BookGraphQLTest {

    @Test
    void testGetAllBooks() {
        String query = "{ allBooks { id title author price } }";

        given()
                .contentType(ContentType.JSON)
                .body("{\"query\": \"" + query.replace("\"", "\\\"") + "\"}")
                .when()
                .post("/graphql")
                .then()
                .statusCode(200)
                .body("data.allBooks", hasSize(greaterThan(0)))
                .body("data.allBooks[0].title", notNullValue());
    }

    @Test
    void testGetBookById() {
        String query = "{ book(id: 1) { id title author price } }";

        given()
                .contentType(ContentType.JSON)
                .body("{\"query\": \"" + query.replace("\"", "\\\"") + "\"}")
                .when()
                .post("/graphql")
                .then()
                .statusCode(200)
                .body("data.book.id", equalTo(1))
                .body("data.book.title", notNullValue());
    }

    @Test
    void testGetBooksByAuthor() {
        String query = "{ booksByAuthor(author: \"Joshua Bloch\") { id title author } }";

        given()
                .contentType(ContentType.JSON)
                .body("{\"query\": \"" + query.replace("\"", "\\\"") + "\"}")
                .when()
                .post("/graphql")
                .then()
                .statusCode(200)
                .body("data.booksByAuthor", hasSize(greaterThan(0)))
                .body("data.booksByAuthor[0].author", equalTo("Joshua Bloch"));
    }

    @Test
    void testGetAvailableBooks() {
        String query = "{ availableBooks { id title available } }";

        given()
                .contentType(ContentType.JSON)
                .body("{\"query\": \"" + query.replace("\"", "\\\"") + "\"}")
                .when()
                .post("/graphql")
                .then()
                .statusCode(200)
                .body("data.availableBooks", hasSize(greaterThan(0)))
                .body("data.availableBooks[0].available", equalTo(true));
    }

    @Test
    void testSearchBooks() {
        String query = "{ searchBooks(query: \"Java\") { id title author } }";

        given()
                .contentType(ContentType.JSON)
                .body("{\"query\": \"" + query.replace("\"", "\\\"") + "\"}")
                .when()
                .post("/graphql")
                .then()
                .statusCode(200)
                .body("data.searchBooks", hasSize(greaterThan(0)));
    }

    @Test
    void testCreateBook() {
        String mutation = "mutation { createBook(title: \"New Book\", author: \"Test Author\", isbn: \"123-456\", price: 29.99, pages: 300) { id title author } }";

        given()
                .contentType(ContentType.JSON)
                .body("{\"query\": \"" + mutation.replace("\"", "\\\"") + "\"}")
                .when()
                .post("/graphql")
                .then()
                .statusCode(200)
                .body("data.createBook.id", notNullValue())
                .body("data.createBook.title", equalTo("New Book"));
    }

    @Test
    void testUpdateBook() {
        String mutation = "mutation { updateBook(id: 1, title: \"Updated Title\", author: \"Updated Author\", price: 49.99) { id title author price } }";

        given()
                .contentType(ContentType.JSON)
                .body("{\"query\": \"" + mutation.replace("\"", "\\\"") + "\"}")
                .when()
                .post("/graphql")
                .then()
                .statusCode(200)
                .body("data.updateBook.title", equalTo("Updated Title"));
    }

    @Test
    void testDeleteBook() {
        String mutation = "mutation { deleteBook(id: 1) }";

        given()
                .contentType(ContentType.JSON)
                .body("{\"query\": \"" + mutation.replace("\"", "\\\"") + "\"}")
                .when()
                .post("/graphql")
                .then()
                .statusCode(200)
                .body("data.deleteBook", equalTo(true));
    }

    @Test
    void testGraphQLSchema() {
        given()
                .when()
                .get("/graphql/schema.graphql")
                .then()
                .statusCode(200)
                .body(containsString("type Query"))
                .body(containsString("type Mutation"));
    }
}