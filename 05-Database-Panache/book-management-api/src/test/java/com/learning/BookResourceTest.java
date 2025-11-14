package com.learning;

import com.learning.entity.Book;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.Matchers.greaterThan;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BookResourceTest {

    @Test
    @Order(1)
    public void testGetAllBooks() {
        given()
            .when().get("/api/books")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(2)
    public void testGetBookById() {
        given()
            .pathParam("id", 1)
            .when().get("/api/books/{id}")
            .then()
            .statusCode(200)
            .body("id", is(1))
            .body("title", notNullValue())
            .body("author", notNullValue());
    }

    @Test
    @Order(3)
    public void testGetBookByIdNotFound() {
        given()
            .pathParam("id", 9999)
            .when().get("/api/books/{id}")
            .then()
            .statusCode(404);
    }

    @Test
    @Order(4)
    public void testGetBookByIsbn() {
        given()
            .pathParam("isbn", "978-0132350884")
            .when().get("/api/books/isbn/{isbn}")
            .then()
            .statusCode(200)
            .body("isbn", is("978-0132350884"))
            .body("title", is("Clean Code"));
    }

    @Test
    @Order(5)
    public void testGetBooksByAuthor() {
        given()
            .pathParam("author", "Robert C. Martin")
            .when().get("/api/books/author/{author}")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0))
            .body("[0].author", is("Robert C. Martin"));
    }

    @Test
    @Order(6)
    public void testGetBooksByGenre() {
        given()
            .pathParam("genre", "Programming")
            .when().get("/api/books/genre/{genre}")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(7)
    public void testGetAvailableBooks() {
        given()
            .when().get("/api/books/available")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(8)
    public void testSearchBooks() {
        given()
            .queryParam("title", "Clean")
            .when().get("/api/books/search")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(9)
    public void testGetBooksByYearRange() {
        given()
            .queryParam("start", 1990)
            .queryParam("end", 2000)
            .when().get("/api/books/year-range")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(10)
    public void testCountBooks() {
        given()
            .when().get("/api/books/count")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }

    @Test
    @Order(11)
    public void testCreateBook() {
        Book book = new Book();
        book.title = "Test Driven Development";
        book.author = "Kent Beck";
        book.isbn = "978-0321146533";
        book.publishedYear = 2002;
        book.genre = "Programming";
        book.price = new BigDecimal("39.99");
        book.available = true;

        given()
            .contentType(ContentType.JSON)
            .body(book)
            .when().post("/api/books")
            .then()
            .statusCode(201)
            .body("title", is("Test Driven Development"))
            .body("author", is("Kent Beck"))
            .body("id", notNullValue());
    }

    @Test
    @Order(12)
    public void testCreateBookDuplicateIsbn() {
        Book book = new Book();
        book.title = "Duplicate Book";
        book.author = "Test Author";
        book.isbn = "978-0132350884"; // Duplicate ISBN
        book.publishedYear = 2020;
        book.genre = "Test";
        book.price = new BigDecimal("29.99");

        given()
            .contentType(ContentType.JSON)
            .body(book)
            .when().post("/api/books")
            .then()
            .statusCode(409);
    }

    @Test
    @Order(13)
    public void testUpdateBook() {
        Book book = new Book();
        book.title = "Clean Code Updated";
        book.author = "Robert C. Martin";
        book.isbn = "978-0132350884";
        book.publishedYear = 2008;
        book.genre = "Programming";
        book.price = new BigDecimal("49.99");
        book.available = true;

        given()
            .contentType(ContentType.JSON)
            .pathParam("id", 1)
            .body(book)
            .when().put("/api/books/{id}")
            .then()
            .statusCode(200)
            .body("title", is("Clean Code Updated"))
            .body("price", is(49.99f));
    }

    @Test
    @Order(14)
    public void testUpdateBookAvailability() {
        given()
            .pathParam("id", 1)
            .queryParam("available", false)
            .when().patch("/api/books/{id}/availability")
            .then()
            .statusCode(200)
            .body("available", is(false));
    }

    @Test
    @Order(15)
    public void testDeleteBook() {
        given()
            .pathParam("id", 2)
            .when().delete("/api/books/{id}")
            .then()
            .statusCode(204);

        // Verify deletion
        given()
            .pathParam("id", 2)
            .when().get("/api/books/{id}")
            .then()
            .statusCode(404);
    }
}
