package com.learning.resource;

import com.learning.model.Product;
import io.quarkus.test.junit5.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Integration tests for ProductResource.
 */
@QuarkusTest
class ProductResourceTest {

    @BeforeEach
    @Transactional
    void setUp() {
        // Clear all products before each test
        Product.deleteAll();
    }

    @Test
    void testGetAllProducts() {
        given()
                .when()
                .get("/api/products")
                .then()
                .statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    @Transactional
    void testGetAllProductsWithData() {
        Product product = new Product("Laptop", "Gaming laptop", new BigDecimal("1299.99"), 5);
        product.persist();

        given()
                .when()
                .get("/api/products")
                .then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].name", equalTo("Laptop"));
    }

    @Test
    void testCreateProduct() {
        Product product = new Product("Mouse", "Wireless mouse", new BigDecimal("29.99"), 50);

        given()
                .contentType(ContentType.JSON)
                .body(product)
                .when()
                .post("/api/products")
                .then()
                .statusCode(201)
                .body("name", equalTo("Mouse"))
                .body("price", equalTo(29.99f))
                .body("stock", equalTo(50));
    }

    @Test
    void testGetProductById() {
        Product product = new Product("Keyboard", "Mechanical keyboard", new BigDecimal("99.99"), 20);
        product.persist();

        given()
                .when()
                .get("/api/products/" + product.id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Keyboard"))
                .body("price", equalTo(99.99f));
    }

    @Test
    void testGetProductByIdNotFound() {
        given()
                .when()
                .get("/api/products/999")
                .then()
                .statusCode(404)
                .body(containsString("Product not found"));
    }

    @Test
    @Transactional
    void testUpdateProduct() {
        Product product = new Product("Monitor", "4K monitor", new BigDecimal("399.99"), 10);
        product.persist();

        Product updated = new Product("Monitor", "4K monitor updated", new BigDecimal("449.99"), 15);

        given()
                .contentType(ContentType.JSON)
                .body(updated)
                .when()
                .put("/api/products/" + product.id)
                .then()
                .statusCode(200)
                .body("price", equalTo(449.99f))
                .body("stock", equalTo(15));
    }

    @Test
    void testUpdateProductNotFound() {
        Product updated = new Product("Monitor", "Updated", new BigDecimal("449.99"), 15);

        given()
                .contentType(ContentType.JSON)
                .body(updated)
                .when()
                .put("/api/products/999")
                .then()
                .statusCode(404);
    }

    @Test
    @Transactional
    void testDeleteProduct() {
        Product product = new Product("Headphones", "Wireless headphones", new BigDecimal("149.99"), 30);
        product.persist();

        given()
                .when()
                .delete("/api/products/" + product.id)
                .then()
                .statusCode(204);
    }

    @Test
    void testDeleteProductNotFound() {
        given()
                .when()
                .delete("/api/products/999")
                .then()
                .statusCode(404);
    }

    @Test
    void testProductServiceHealth() {
        given()
                .when()
                .get("/api/products/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("service", equalTo("product-service"));
    }
}