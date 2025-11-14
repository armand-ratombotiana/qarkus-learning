package com.learning;

import com.learning.entity.Product;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.Matchers.greaterThan;

/**
 * Tests demonstrating DevServices auto-provisioning
 * PostgreSQL and Redis are automatically started!
 */
@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductResourceTest {

    @Test
    @Order(1)
    public void testGetAllProducts() {
        given()
            .when().get("/api/products")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(2)
    public void testGetProductById() {
        given()
            .pathParam("id", 1)
            .when().get("/api/products/{id}")
            .then()
            .statusCode(200)
            .body("id", is(1))
            .body("name", notNullValue())
            .body("price", notNullValue());
    }

    @Test
    @Order(3)
    public void testGetProductByIdNotFound() {
        given()
            .pathParam("id", 9999)
            .when().get("/api/products/{id}")
            .then()
            .statusCode(404);
    }

    @Test
    @Order(4)
    public void testGetProductsByCategory() {
        given()
            .pathParam("category", "Electronics")
            .when().get("/api/products/category/{category}")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0))
            .body("[0].category", is("Electronics"));
    }

    @Test
    @Order(5)
    public void testGetActiveProducts() {
        given()
            .when().get("/api/products/active")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(6)
    public void testGetInStockProducts() {
        given()
            .when().get("/api/products/in-stock")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(7)
    public void testSearchProducts() {
        given()
            .queryParam("name", "Laptop")
            .when().get("/api/products/search")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(8)
    public void testGetProductsByPriceRange() {
        given()
            .queryParam("min", 0)
            .queryParam("max", 100)
            .when().get("/api/products/price-range")
            .then()
            .statusCode(200)
            .body("$.size()", greaterThan(0));
    }

    @Test
    @Order(9)
    public void testCountProducts() {
        given()
            .when().get("/api/products/count")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }

    @Test
    @Order(10)
    public void testCountByCategory() {
        given()
            .pathParam("category", "Electronics")
            .when().get("/api/products/count/category/{category}")
            .then()
            .statusCode(200)
            .body(notNullValue());
    }

    @Test
    @Order(11)
    public void testCreateProduct() {
        Product product = new Product();
        product.name = "SSD 1TB";
        product.description = "High-speed SSD storage";
        product.price = new BigDecimal("149.99");
        product.category = "Electronics";
        product.stock = 100;
        product.active = true;

        given()
            .contentType(ContentType.JSON)
            .body(product)
            .when().post("/api/products")
            .then()
            .statusCode(201)
            .body("name", is("SSD 1TB"))
            .body("id", notNullValue());
    }

    @Test
    @Order(12)
    public void testUpdateProduct() {
        Product product = new Product();
        product.name = "Laptop Pro 15 Updated";
        product.description = "Updated description";
        product.price = new BigDecimal("1399.99");
        product.category = "Electronics";
        product.stock = 45;
        product.active = true;

        given()
            .contentType(ContentType.JSON)
            .pathParam("id", 1)
            .body(product)
            .when().put("/api/products/{id}")
            .then()
            .statusCode(200)
            .body("name", is("Laptop Pro 15 Updated"))
            .body("price", is(1399.99f));
    }

    @Test
    @Order(13)
    public void testUpdateStock() {
        given()
            .pathParam("id", 1)
            .queryParam("quantity", 100)
            .when().patch("/api/products/{id}/stock")
            .then()
            .statusCode(200)
            .body("stock", is(100));
    }

    @Test
    @Order(14)
    public void testDeleteProduct() {
        given()
            .pathParam("id", 2)
            .when().delete("/api/products/{id}")
            .then()
            .statusCode(204);

        // Verify deletion
        given()
            .pathParam("id", 2)
            .when().get("/api/products/{id}")
            .then()
            .statusCode(404);
    }
}
