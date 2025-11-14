package com.learning.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Book entity using Panache Active Record pattern
 */
@Entity
public class Book extends PanacheEntity {

    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    @Column(nullable = false, length = 200)
    public String title;

    @NotBlank(message = "Author is required")
    @Size(min = 1, max = 100, message = "Author must be between 1 and 100 characters")
    @Column(nullable = false, length = 100)
    public String author;

    @NotBlank(message = "ISBN is required")
    @Pattern(regexp = "^978-\\d{10}$", message = "ISBN must be in format 978-XXXXXXXXXX")
    @Column(nullable = false, unique = true, length = 17)
    public String isbn;

    @NotNull(message = "Published year is required")
    @Min(value = 1000, message = "Published year must be after 1000")
    @Max(value = 2100, message = "Published year must be before 2100")
    @Column(nullable = false)
    public Integer publishedYear;

    @NotBlank(message = "Genre is required")
    @Size(min = 1, max = 50, message = "Genre must be between 1 and 50 characters")
    @Column(nullable = false, length = 50)
    public String genre;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @DecimalMax(value = "10000.0", message = "Price must be less than 10000")
    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal price;

    @Column(nullable = false)
    public Boolean available = true;

    // Constructors
    public Book() {
    }

    public Book(String title, String author, String isbn, Integer publishedYear, String genre, BigDecimal price) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
        this.genre = genre;
        this.price = price;
        this.available = true;
    }

    // Custom finder methods (Active Record Pattern)
    public static Book findByIsbn(String isbn) {
        return find("isbn", isbn).firstResult();
    }

    public static java.util.List<Book> findByAuthor(String author) {
        return list("author", author);
    }

    public static java.util.List<Book> findByGenre(String genre) {
        return list("genre", genre);
    }

    public static java.util.List<Book> findAvailableBooks() {
        return list("available", true);
    }

    public static java.util.List<Book> findByYearRange(Integer startYear, Integer endYear) {
        return list("publishedYear between ?1 and ?2", startYear, endYear);
    }

    public static java.util.List<Book> searchByTitle(String titlePart) {
        return list("LOWER(title) LIKE LOWER(?1)", "%" + titlePart + "%");
    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", isbn='" + isbn + '\'' +
                ", publishedYear=" + publishedYear +
                ", genre='" + genre + '\'' +
                ", price=" + price +
                ", available=" + available +
                '}';
    }
}
