package com.learning.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Product entity with Panache Active Record
 */
@Entity
public class Product extends PanacheEntity {

    @NotBlank(message = "Name is required")
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    @Column(nullable = false, length = 100)
    public String name;

    @Size(max = 500, message = "Description must be less than 500 characters")
    @Column(length = 500)
    public String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @DecimalMax(value = "1000000.0", message = "Price must be less than 1,000,000")
    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal price;

    @NotBlank(message = "Category is required")
    @Size(min = 1, max = 50, message = "Category must be between 1 and 50 characters")
    @Column(nullable = false, length = 50)
    public String category;

    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    @Column(nullable = false)
    public Integer stock;

    @Column(nullable = false)
    public Boolean active = true;

    // Custom finder methods
    public static List<Product> findByCategory(String category) {
        return list("category", category);
    }

    public static List<Product> findActiveProducts() {
        return list("active", true);
    }

    public static List<Product> findInStock() {
        return list("stock > 0 AND active = true");
    }

    public static List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return list("price between ?1 and ?2", minPrice, maxPrice);
    }

    public static List<Product> searchByName(String namePart) {
        return list("LOWER(name) LIKE LOWER(?1)", "%" + namePart + "%");
    }

    public static long countByCategory(String category) {
        return count("category", category);
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", active=" + active +
                '}';
    }
}
