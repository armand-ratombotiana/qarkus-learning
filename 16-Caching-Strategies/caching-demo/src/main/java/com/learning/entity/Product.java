package com.learning.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product extends PanacheEntity {

    @NotBlank(message = "Product name is required")
    @Column(nullable = false)
    public String name;

    @Column(columnDefinition = "TEXT")
    public String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal price;

    @NotBlank(message = "Category is required")
    @Column(nullable = false)
    public String category;

    @Column(name = "stock_quantity")
    public Integer stockQuantity = 0;

    @Column(name = "image_url")
    public String imageUrl;

    @Column(nullable = false)
    public Boolean active = true;

    @Column(name = "view_count")
    public Long viewCount = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    public LocalDateTime createdAt;

    @Column(name = "updated_at")
    public LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Custom queries
    public static List<Product> findByCategory(String category) {
        return list("category", category);
    }

    public static List<Product> findActive() {
        return list("active", true);
    }

    public static List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return list("price >= ?1 and price <= ?2", minPrice, maxPrice);
    }

    public static List<Product> searchByName(String searchTerm) {
        return list("LOWER(name) LIKE LOWER(?1)", "%" + searchTerm + "%");
    }
}