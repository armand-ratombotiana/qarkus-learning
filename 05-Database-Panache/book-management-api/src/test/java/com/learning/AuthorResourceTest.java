package com.learning;

import com.learning.entity.Author;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;

import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AuthorResourceTest {

    @Test
    @Order(1)
    public void testCreateAuthor() {
        Author author = new Author();
        author.setName("Martin Fowler");
        author.setEmail("martin@fowler.com");
        author.setBirthDate(LocalDate.of(1963, 12, 18));
        author.setCountry("UK");
        author.setBiography("Software developer, author and speaker");

        given()
            .contentType(ContentType.JSON)
            .body(author)
            .when().post("/api/authors")
            .then()
            .statusCode(201)
            .body("name", is("Martin Fowler"))
            .body("email", is("martin@fowler.com"))
            .body("id", notNullValue());
    }

    @Test
    @Order(2)
    public void testGetAllAuthors() {
        given()
            .when().get("/api/authors")
            .then()
            .statusCode(200)
            .body("$.size()", is(1));
    }

    @Test
    @Order(3)
    public void testGetAuthorById() {
        given()
            .pathParam("id", 1)
            .when().get("/api/authors/{id}")
            .then()
            .statusCode(200)
            .body("id", is(1))
            .body("name", is("Martin Fowler"));
    }

    @Test
    @Order(4)
    public void testGetAuthorByEmail() {
        given()
            .pathParam("email", "martin@fowler.com")
            .when().get("/api/authors/email/{email}")
            .then()
            .statusCode(200)
            .body("email", is("martin@fowler.com"));
    }

    @Test
    @Order(5)
    public void testSearchAuthors() {
        given()
            .queryParam("name", "Fowler")
            .when().get("/api/authors/search")
            .then()
            .statusCode(200)
            .body("$.size()", is(1));
    }

    @Test
    @Order(6)
    public void testUpdateAuthor() {
        Author author = new Author();
        author.setName("Martin Fowler");
        author.setEmail("martin@fowler.com");
        author.setBirthDate(LocalDate.of(1963, 12, 18));
        author.setCountry("United Kingdom");
        author.setBiography("Software developer, author and international speaker");

        given()
            .contentType(ContentType.JSON)
            .pathParam("id", 1)
            .body(author)
            .when().put("/api/authors/{id}")
            .then()
            .statusCode(200)
            .body("country", is("United Kingdom"));
    }

    @Test
    @Order(7)
    public void testCountAuthors() {
        given()
            .when().get("/api/authors/count")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }
}
