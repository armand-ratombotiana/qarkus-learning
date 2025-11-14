package com.learning.graphql;

import io.quarkus.cache.CacheInvalidate;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * BookService provides business logic for books with caching.
 */
@ApplicationScoped
public class BookService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookService.class);

    private final Map<Long, Book> books = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public BookService() {
        // Initialize with sample data
        initializeSampleData();
    }

    /**
     * Gets all books.
     *
     * @return list of all books
     */
    public List<Book> getAllBooks() {
        LOGGER.info("Getting all books");
        return new ArrayList<>(books.values());
    }

    /**
     * Gets a book by ID with caching.
     *
     * @param id the book ID
     * @return the book if found
     */
    @CacheResult(cacheName = "books")
    public Book getBookById(Long id) {
        LOGGER.info("Getting book with ID: {}", id);
        return books.get(id);
    }

    /**
     * Gets books by author.
     *
     * @param author the author name
     * @return list of books by author
     */
    public List<Book> getBooksByAuthor(String author) {
        LOGGER.info("Getting books by author: {}", author);
        return books.values().stream()
                .filter(b -> b.getAuthor().equalsIgnoreCase(author))
                .toList();
    }

    /**
     * Gets available books.
     *
     * @return list of available books
     */
    public List<Book> getAvailableBooks() {
        LOGGER.info("Getting available books");
        return books.values().stream()
                .filter(Book::getAvailable)
                .toList();
    }

    /**
     * Creates a new book.
     *
     * @param book the book to create
     * @return the created book
     */
    public Book createBook(Book book) {
        LOGGER.info("Creating book: {}", book.getTitle());
        Long id = idGenerator.getAndIncrement();
        book.setId(id);
        books.put(id, book);
        return book;
    }

    /**
     * Updates a book and invalidates cache.
     *
     * @param id the book ID
     * @param book the updated book data
     * @return the updated book
     */
    @CacheInvalidate(cacheName = "books")
    public Book updateBook(Long id, Book book) {
        LOGGER.info("Updating book with ID: {}", id);
        if (books.containsKey(id)) {
            book.setId(id);
            books.put(id, book);
            return book;
        }
        return null;
    }

    /**
     * Deletes a book and invalidates cache.
     *
     * @param id the book ID
     * @return true if deleted
     */
    @CacheInvalidate(cacheName = "books")
    public boolean deleteBook(Long id) {
        LOGGER.info("Deleting book with ID: {}", id);
        return books.remove(id) != null;
    }

    /**
     * Searches books by title.
     *
     * @param query the search query
     * @return list of matching books
     */
    public List<Book> searchBooks(String query) {
        LOGGER.info("Searching books with query: {}", query);
        String lowerQuery = query.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(lowerQuery) ||
                           b.getAuthor().toLowerCase().contains(lowerQuery))
                .toList();
    }

    /**
     * Initializes sample data.
     */
    private void initializeSampleData() {
        createBook(new Book(null, "Effective Java", "Joshua Bloch", "978-0134685991", 
                           new BigDecimal("45.99"), 416));
        createBook(new Book(null, "Clean Code", "Robert C. Martin", "978-0132350884", 
                           new BigDecimal("39.99"), 464));
        createBook(new Book(null, "Design Patterns", "Gang of Four", "978-0201633610", 
                           new BigDecimal("54.99"), 395));
        createBook(new Book(null, "Refactoring", "Martin Fowler", "978-0201485677", 
                           new BigDecimal("49.99"), 418));
    }
}