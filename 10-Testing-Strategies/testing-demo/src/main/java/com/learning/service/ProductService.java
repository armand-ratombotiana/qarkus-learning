package com.learning.service;

import com.learning.model.Product;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * ProductService handles business logic for products.
 */
@ApplicationScoped
public class ProductService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductService.class);

    /**
     * Gets all products.
     *
     * @return list of all products
     */
    public List<Product> getAllProducts() {
        LOGGER.info("Fetching all products");
        return Product.listAll();
    }

    /**
     * Gets a product by ID.
     *
     * @param id the product ID
     * @return the product if found
     */
    public Optional<Product> getProductById(Long id) {
        LOGGER.info("Fetching product with ID: {}", id);
        return Product.findByIdOptional(id);
    }

    /**
     * Gets all active products.
     *
     * @return list of active products
     */
    public List<Product> getActiveProducts() {
        LOGGER.info("Fetching active products");
        return Product.find("active", true).list();
    }

    /**
     * Creates a new product.
     *
     * @param product the product to create
     * @return the created product
     */
    @Transactional
    public Product createProduct(Product product) {
        LOGGER.info("Creating product: {}", product.name);
        product.persist();
        return product;
    }

    /**
     * Updates an existing product.
     *
     * @param id the product ID
     * @param product the updated product data
     * @return the updated product if found
     */
    @Transactional
    public Optional<Product> updateProduct(Long id, Product product) {
        LOGGER.info("Updating product with ID: {}", id);
        Optional<Product> existingProduct = Product.findByIdOptional(id);
        
        if (existingProduct.isPresent()) {
            Product p = existingProduct.get();
            p.name = product.name;
            p.description = product.description;
            p.price = product.price;
            p.stock = product.stock;
            p.active = product.active;
            p.persist();
            LOGGER.info("Product updated successfully: {}", id);
        }
        
        return existingProduct;
    }

    /**
     * Deletes a product.
     *
     * @param id the product ID
     * @return true if deleted, false if not found
     */
    @Transactional
    public boolean deleteProduct(Long id) {
        LOGGER.info("Deleting product with ID: {}", id);
        return Product.deleteById(id);
    }

    /**
     * Reduces product stock.
     *
     * @param id the product ID
     * @param quantity the quantity to reduce
     * @return true if successful, false if insufficient stock
     */
    @Transactional
    public boolean reduceStock(Long id, Integer quantity) {
        LOGGER.info("Reducing stock for product {}: {}", id, quantity);
        Optional<Product> product = Product.findByIdOptional(id);
        
        if (product.isPresent()) {
            Product p = product.get();
            if (p.stock >= quantity) {
                p.stock -= quantity;
                p.persist();
                LOGGER.info("Stock reduced successfully for product: {}", id);
                return true;
            }
        }
        
        LOGGER.warn("Failed to reduce stock for product: {}", id);
        return false;
    }

    /**
     * Gets products by price range.
     *
     * @param minPrice the minimum price
     * @param maxPrice the maximum price
     * @return list of products in the price range
     */
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        LOGGER.info("Fetching products between {} and {}", minPrice, maxPrice);
        return Product.find("price >= ?1 and price <= ?2", minPrice, maxPrice).list();
    }

    /**
     * Gets low stock products.
     *
     * @param threshold the stock threshold
     * @return list of products with stock below threshold
     */
    public List<Product> getLowStockProducts(Integer threshold) {
        LOGGER.info("Fetching products with stock below: {}", threshold);
        return Product.find("stock < ?1", threshold).list();
    }
}