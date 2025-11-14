package com.learning.graphql;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.inject.Inject;
import org.eclipse.microprofile.graphql.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

/**
 * GraphQL API for books.
 */
@GraphQLApi
public class BookGraphQL {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookGraphQL.class);

    @Inject
    BookService bookService;

    @Inject
    MeterRegistry meterRegistry;

    /**
     * Gets all books.
     *
     * @return list of all books
     */
    @Query("allBooks")
    @Description("Get all books")
    public List<Book> getAllBooks() {
        LOGGER.info("GraphQL query: allBooks");
        meterRegistry.counter("graphql.query.allBooks").increment();
        return bookService.getAllBooks();
    }

    /**
     * Gets a book by ID.
     *
     * @param id the book ID
     * @return the book
     */
    @Query("book")
    @Description("Get a book by ID")
    public Book getBook(@Name("id") Long id) {
        LOGGER.info("GraphQL query: book(id={})", id);
        meterRegistry.counter("graphql.query.book").increment();
        return bookService.getBookById(id);
    }

    /**
     * Gets books by author.
     *
     * @param author the author name
     * @return list of books by author
     */
    @Query("booksByAuthor")
    @Description("Get books by author")
    public List<Book> getBooksByAuthor(@Name("author") String author) {
        LOGGER.info("GraphQL query: booksByAuthor(author={})", author);
        meterRegistry.counter("graphql.query.booksByAuthor").increment();
        return bookService.getBooksByAuthor(author);
    }

    /**
     * Gets available books.
     *
     * @return list of available books
     */
    @Query("availableBooks")
    @Description("Get available books")
    public List<Book> getAvailableBooks() {
        LOGGER.info("GraphQL query: availableBooks");
        meterRegistry.counter("graphql.query.availableBooks").increment();
        return bookService.getAvailableBooks();
    }

    /**
     * Searches books.
     *
     * @param query the search query
     * @return list of matching books
     */
    @Query("searchBooks")
    @Description("Search books by title or author")
    public List<Book> searchBooks(@Name("query") String query) {
        LOGGER.info("GraphQL query: searchBooks(query={})", query);
        meterRegistry.counter("graphql.query.searchBooks").increment();
        return bookService.searchBooks(query);
    }

    /**
     * Creates a new book.
     *
     * @param title the book title
     * @param author the book author
     * @param isbn the book ISBN
     * @param price the book price
     * @param pages the number of pages
     * @return the created book
     */
    @Mutation("createBook")
    @Description("Create a new book")
    public Book createBook(
            @Name("title") String title,
            @Name("author") String author,
            @Name("isbn") String isbn,
            @Name("price") BigDecimal price,
            @Name("pages") Integer pages) {
        LOGGER.info("GraphQL mutation: createBook(title={})", title);
        meterRegistry.counter("graphql.mutation.createBook").increment();
        
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setPrice(price);
        book.setPages(pages);
        
        return bookService.createBook(book);
    }

    /**
     * Updates a book.
     *
     * @param id the book ID
     * @param title the new title
     * @param author the new author
     * @param price the new price
     * @return the updated book
     */
    @Mutation("updateBook")
    @Description("Update a book")
    public Book updateBook(
            @Name("id") Long id,
            @Name("title") String title,
            @Name("author") String author,
            @Name("price") BigDecimal price) {
        LOGGER.info("GraphQL mutation: updateBook(id={})", id);
        meterRegistry.counter("graphql.mutation.updateBook").increment();
        
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setPrice(price);
        
        return bookService.updateBook(id, book);
    }

    /**
     * Deletes a book.
     *
     * @param id the book ID
     * @return true if deleted
     */
    @Mutation("deleteBook")
    @Description("Delete a book")
    public Boolean deleteBook(@Name("id") Long id) {
        LOGGER.info("GraphQL mutation: deleteBook(id={})", id);
        meterRegistry.counter("graphql.mutation.deleteBook").increment();
        return bookService.deleteBook(id);
    }
}