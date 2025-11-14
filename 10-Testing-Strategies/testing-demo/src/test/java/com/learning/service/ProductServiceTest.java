package com.learning.service;

import com.learning.model.Product;
import io.quarkus.test.junit5.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ProductService.
 */
@QuarkusTest
class ProductServiceTest {

    @Inject
    ProductService productService;

    @BeforeEach
    @Transactional
    void setUp() {
        // Clear all products before each test
        Product.deleteAll();
    }

    @Test
    @Transactional
    void testCreateProduct() {
        Product product = new Product("Laptop", "High-performance laptop", new BigDecimal("999.99"), 10);
        Product created = productService.createProduct(product);

        assertNotNull(created.id);
        assertEquals("Laptop", created.name);
        assertEquals(new BigDecimal("999.99"), created.price);
    }

    @Test
    @Transactional
    void testGetProductById() {
        Product product = new Product("Mouse", "Wireless mouse", new BigDecimal("29.99"), 50);
        Product created = productService.createProduct(product);

        Optional<Product> found = productService.getProductById(created.id);

        assertTrue(found.isPresent());
        assertEquals("Mouse", found.get().name);
    }

    @Test
    @Transactional
    void testGetProductByIdNotFound() {
        Optional<Product> found = productService.getProductById(999L);

        assertFalse(found.isPresent());
    }

    @Test
    @Transactional
    void testGetAllProducts() {
        productService.createProduct(new Product("Product1", "Desc1", new BigDecimal("10.00"), 5));
        productService.createProduct(new Product("Product2", "Desc2", new BigDecimal("20.00"), 10));

        List<Product> products = productService.getAllProducts();

        assertEquals(2, products.size());
    }

    @Test
    @Transactional
    void testGetActiveProducts() {
        Product active = new Product("Active", "Active product", new BigDecimal("50.00"), 20);
        active.active = true;
        productService.createProduct(active);

        Product inactive = new Product("Inactive", "Inactive product", new BigDecimal("50.00"), 20);
        inactive.active = false;
        productService.createProduct(inactive);

        List<Product> activeProducts = productService.getActiveProducts();

        assertEquals(1, activeProducts.size());
        assertEquals("Active", activeProducts.get(0).name);
    }

    @Test
    @Transactional
    void testUpdateProduct() {
        Product product = new Product("Original", "Original desc", new BigDecimal("100.00"), 10);
        Product created = productService.createProduct(product);

        Product updated = new Product("Updated", "Updated desc", new BigDecimal("150.00"), 15);
        Optional<Product> result = productService.updateProduct(created.id, updated);

        assertTrue(result.isPresent());
        assertEquals("Updated", result.get().name);
        assertEquals(new BigDecimal("150.00"), result.get().price);
    }

    @Test
    @Transactional
    void testDeleteProduct() {
        Product product = new Product("ToDelete", "Delete me", new BigDecimal("50.00"), 5);
        Product created = productService.createProduct(product);

        boolean deleted = productService.deleteProduct(created.id);

        assertTrue(deleted);
        assertFalse(productService.getProductById(created.id).isPresent());
    }

    @Test
    @Transactional
    void testReduceStock() {
        Product product = new Product("Stock", "Stock test", new BigDecimal("50.00"), 100);
        Product created = productService.createProduct(product);

        boolean reduced = productService.reduceStock(created.id, 30);

        assertTrue(reduced);
        assertEquals(70, productService.getProductById(created.id).get().stock);
    }

    @Test
    @Transactional
    void testReduceStockInsufficientStock() {
        Product product = new Product("Stock", "Stock test", new BigDecimal("50.00"), 10);
        Product created = productService.createProduct(product);

        boolean reduced = productService.reduceStock(created.id, 20);

        assertFalse(reduced);
        assertEquals(10, productService.getProductById(created.id).get().stock);
    }

    @Test
    @Transactional
    void testGetProductsByPriceRange() {
        productService.createProduct(new Product("Cheap", "Cheap item", new BigDecimal("10.00"), 5));
        productService.createProduct(new Product("Medium", "Medium item", new BigDecimal("50.00"), 10));
        productService.createProduct(new Product("Expensive", "Expensive item", new BigDecimal("100.00"), 3));

        List<Product> products = productService.getProductsByPriceRange(
                new BigDecimal("20.00"), 
                new BigDecimal("80.00")
        );

        assertEquals(1, products.size());
        assertEquals("Medium", products.get(0).name);
    }

    @Test
    @Transactional
    void testGetLowStockProducts() {
        productService.createProduct(new Product("LowStock", "Low stock", new BigDecimal("50.00"), 5));
        productService.createProduct(new Product("HighStock", "High stock", new BigDecimal("50.00"), 100));

        List<Product> lowStock = productService.getLowStockProducts(10);

        assertEquals(1, lowStock.size());
        assertEquals("LowStock", lowStock.get(0).name);
    }
}