package com.learning.service;

import com.learning.entity.Product;
import io.quarkus.cache.CacheInvalidate;
import io.quarkus.cache.CacheInvalidateAll;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
public class ProductService {

    private static final Logger LOG = Logger.getLogger(ProductService.class);

    /**
     * Cache-Aside Pattern: Get product by ID
     * Result is cached automatically
     */
    @CacheResult(cacheName = "product-cache")
    public Product getProductById(Long id) {
        LOG.infof("Fetching product from database: %d", id);
        simulateSlowQuery(); // Simulate database delay
        return Product.findById(id);
    }

    /**
     * Cache-Aside Pattern: Get all products by category
     */
    @CacheResult(cacheName = "product-cache")
    public List<Product> getProductsByCategory(String category) {
        LOG.infof("Fetching products by category from database: %s", category);
        simulateSlowQuery();
        return Product.findByCategory(category);
    }

    /**
     * Cache-Aside Pattern: Search products
     */
    @CacheResult(cacheName = "product-cache")
    public List<Product> searchProducts(String searchTerm) {
        LOG.infof("Searching products in database: %s", searchTerm);
        simulateSlowQuery();
        return Product.searchByName(searchTerm);
    }

    /**
     * Get all active products (cached)
     */
    @CacheResult(cacheName = "product-cache")
    public List<Product> getAllActiveProducts() {
        LOG.info("Fetching all active products from database");
        simulateSlowQuery();
        return Product.findActive();
    }

    /**
     * Get products by price range (cached)
     */
    @CacheResult(cacheName = "product-cache")
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        LOG.infof("Fetching products by price range: %s - %s", minPrice, maxPrice);
        simulateSlowQuery();
        return Product.findByPriceRange(minPrice, maxPrice);
    }

    /**
     * Write-Through Pattern: Create product and invalidate cache
     */
    @Transactional
    @CacheInvalidateAll(cacheName = "product-cache")
    public Product createProduct(Product product) {
        LOG.infof("Creating new product: %s", product.name);
        product.persist();
        return product;
    }

    /**
     * Write-Through Pattern: Update product and invalidate specific cache entry
     */
    @Transactional
    @CacheInvalidate(cacheName = "product-cache")
    public Product updateProduct(Long id, Product updatedProduct) {
        LOG.infof("Updating product: %d", id);
        Product product = Product.findById(id);
        if (product != null) {
            product.name = updatedProduct.name;
            product.description = updatedProduct.description;
            product.price = updatedProduct.price;
            product.category = updatedProduct.category;
            product.stockQuantity = updatedProduct.stockQuantity;
            product.imageUrl = updatedProduct.imageUrl;
            product.active = updatedProduct.active;
        }
        return product;
    }

    /**
     * Write-Through Pattern: Delete product and invalidate cache
     */
    @Transactional
    @CacheInvalidate(cacheName = "product-cache")
    public boolean deleteProduct(Long id) {
        LOG.infof("Deleting product: %d", id);
        return Product.deleteById(id);
    }

    /**
     * Increment view count (no caching to ensure accuracy)
     */
    @Transactional
    public void incrementViewCount(Long id) {
        Product product = Product.findById(id);
        if (product != null) {
            product.viewCount++;
        }
    }

    /**
     * Invalidate all product cache entries
     */
    @CacheInvalidateAll(cacheName = "product-cache")
    public void clearProductCache() {
        LOG.info("Clearing all product cache entries");
    }

    /**
     * Get product count (not cached - real-time data)
     */
    public long getProductCount() {
        return Product.count();
    }

    /**
     * Simulate slow database query
     */
    private void simulateSlowQuery() {
        try {
            Thread.sleep(1000); // 1 second delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}