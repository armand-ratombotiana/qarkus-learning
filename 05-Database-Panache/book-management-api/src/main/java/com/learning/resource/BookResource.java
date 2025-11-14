package com.learning.resource;

import com.learning.entity.Book;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.List;

/**
 * REST API for Book Management using Panache Active Record
 */
@Path("/api/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookResource {

    private static final Logger LOG = Logger.getLogger(BookResource.class);

    @GET
    public List<Book> getAllBooks() {
        LOG.info("Fetching all books");
        return Book.listAll();
    }

    @GET
    @Path("/{id}")
    public Response getBookById(@PathParam("id") Long id) {
        LOG.infof("Fetching book by id: %d", id);
        Book book = Book.findById(id);
        if (book == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Book not found with id: " + id)
                .build();
        }
        return Response.ok(book).build();
    }

    @GET
    @Path("/isbn/{isbn}")
    public Response getBookByIsbn(@PathParam("isbn") String isbn) {
        LOG.infof("Fetching book by ISBN: %s", isbn);
        Book book = Book.findByIsbn(isbn);
        if (book == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Book not found with ISBN: " + isbn)
                .build();
        }
        return Response.ok(book).build();
    }

    @GET
    @Path("/author/{author}")
    public List<Book> getBooksByAuthor(@PathParam("author") String author) {
        LOG.infof("Fetching books by author: %s", author);
        return Book.findByAuthor(author);
    }

    @GET
    @Path("/genre/{genre}")
    public List<Book> getBooksByGenre(@PathParam("genre") String genre) {
        LOG.infof("Fetching books by genre: %s", genre);
        return Book.findByGenre(genre);
    }

    @GET
    @Path("/available")
    public List<Book> getAvailableBooks() {
        LOG.info("Fetching available books");
        return Book.findAvailableBooks();
    }

    @GET
    @Path("/search")
    public List<Book> searchBooks(@QueryParam("title") String title) {
        LOG.infof("Searching books with title containing: %s", title);
        if (title == null || title.trim().isEmpty()) {
            return Book.listAll();
        }
        return Book.searchByTitle(title);
    }

    @GET
    @Path("/year-range")
    public List<Book> getBooksByYearRange(
        @QueryParam("start") @DefaultValue("1000") Integer startYear,
        @QueryParam("end") @DefaultValue("2100") Integer endYear
    ) {
        LOG.infof("Fetching books published between %d and %d", startYear, endYear);
        return Book.findByYearRange(startYear, endYear);
    }

    @GET
    @Path("/count")
    public long countBooks() {
        long count = Book.count();
        LOG.infof("Total books: %d", count);
        return count;
    }

    @POST
    @Transactional
    public Response createBook(@Valid Book book) {
        LOG.infof("Creating book: %s", book.title);

        // Check for duplicate ISBN
        Book existing = Book.findByIsbn(book.isbn);
        if (existing != null) {
            return Response.status(Response.Status.CONFLICT)
                .entity("Book already exists with ISBN: " + book.isbn)
                .build();
        }

        book.persist();
        LOG.infof("Book created with id: %d", book.id);
        return Response.status(Response.Status.CREATED).entity(book).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response updateBook(@PathParam("id") Long id, @Valid Book updatedBook) {
        LOG.infof("Updating book: %d", id);

        Book book = Book.findById(id);
        if (book == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Book not found with id: " + id)
                .build();
        }

        // Update fields
        book.title = updatedBook.title;
        book.author = updatedBook.author;
        book.publishedYear = updatedBook.publishedYear;
        book.genre = updatedBook.genre;
        book.price = updatedBook.price;
        book.available = updatedBook.available;

        // ISBN update check
        if (!book.isbn.equals(updatedBook.isbn)) {
            Book existingWithIsbn = Book.findByIsbn(updatedBook.isbn);
            if (existingWithIsbn != null) {
                return Response.status(Response.Status.CONFLICT)
                    .entity("Another book exists with ISBN: " + updatedBook.isbn)
                    .build();
            }
            book.isbn = updatedBook.isbn;
        }

        LOG.infof("Book updated: %d", id);
        return Response.ok(book).build();
    }

    @PATCH
    @Path("/{id}/availability")
    @Transactional
    public Response updateAvailability(
        @PathParam("id") Long id,
        @QueryParam("available") @DefaultValue("true") Boolean available
    ) {
        LOG.infof("Updating book %d availability to %b", id, available);

        Book book = Book.findById(id);
        if (book == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Book not found with id: " + id)
                .build();
        }

        book.available = available;
        return Response.ok(book).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response deleteBook(@PathParam("id") Long id) {
        LOG.infof("Deleting book: %d", id);

        Book book = Book.findById(id);
        if (book == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Book not found with id: " + id)
                .build();
        }

        book.delete();
        LOG.infof("Book deleted: %d", id);
        return Response.noContent().build();
    }
}
