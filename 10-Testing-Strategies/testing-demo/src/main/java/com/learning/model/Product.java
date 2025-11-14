package com.learning.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * Product entity representing a product in the catalog.
 */
@Entity
@Table(name = "products")
public class Product extends PanacheEntity {

    @NotBlank(message = "Product name is required")
    @Column(nullable = false)
    public String name;

    @NotBlank(message = "Product description is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    public String description;

    @Positive(message = "Price must be greater than 0")
    @Column(nullable = false)
    public BigDecimal price;

    @Positive(message = "Stock must be greater than or equal to 0")
    @Column(nullable = false)
    public Integer stock;

    @Column(nullable = false)
    public Boolean active = true;

    // Constructors
    public Product() {
    }

    public Product(String name, String description, BigDecimal price, Integer stock) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.active = true;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", active=" + active +
                '}';
    }
}