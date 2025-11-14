package com.learning.resource;

import com.learning.entity.Author;
import com.learning.repository.AuthorRepository;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.List;

/**
 * REST API for Author Management using Panache Repository pattern
 */
@Path("/api/authors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthorResource {

    private static final Logger LOG = Logger.getLogger(AuthorResource.class);

    @Inject
    AuthorRepository authorRepository;

    @GET
    public List<Author> getAllAuthors() {
        LOG.info("Fetching all authors");
        return authorRepository.listAll();
    }

    @GET
    @Path("/{id}")
    public Response getAuthorById(@PathParam("id") Long id) {
        LOG.infof("Fetching author by id: %d", id);
        Author author = authorRepository.findById(id);
        if (author == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Author not found with id: " + id)
                .build();
        }
        return Response.ok(author).build();
    }

    @GET
    @Path("/email/{email}")
    public Response getAuthorByEmail(@PathParam("email") String email) {
        LOG.infof("Fetching author by email: %s", email);
        Author author = authorRepository.findByEmail(email);
        if (author == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Author not found with email: " + email)
                .build();
        }
        return Response.ok(author).build();
    }

    @GET
    @Path("/country/{country}")
    public List<Author> getAuthorsByCountry(@PathParam("country") String country) {
        LOG.infof("Fetching authors from country: %s", country);
        return authorRepository.findByCountry(country);
    }

    @GET
    @Path("/search")
    public List<Author> searchAuthors(@QueryParam("name") String name) {
        LOG.infof("Searching authors with name containing: %s", name);
        if (name == null || name.trim().isEmpty()) {
            return authorRepository.listAll();
        }
        return authorRepository.searchByName(name);
    }

    @GET
    @Path("/count")
    public long countAuthors() {
        long count = authorRepository.count();
        LOG.infof("Total authors: %d", count);
        return count;
    }

    @POST
    @Transactional
    public Response createAuthor(@Valid Author author) {
        LOG.infof("Creating author: %s", author.getName());

        // Check for duplicate email
        if (author.getEmail() != null) {
            Author existing = authorRepository.findByEmail(author.getEmail());
            if (existing != null) {
                return Response.status(Response.Status.CONFLICT)
                    .entity("Author already exists with email: " + author.getEmail())
                    .build();
            }
        }

        authorRepository.persist(author);
        LOG.infof("Author created with id: %d", author.getId());
        return Response.status(Response.Status.CREATED).entity(author).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response updateAuthor(@PathParam("id") Long id, @Valid Author updatedAuthor) {
        LOG.infof("Updating author: %d", id);

        Author author = authorRepository.findById(id);
        if (author == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Author not found with id: " + id)
                .build();
        }

        // Update fields
        author.setName(updatedAuthor.getName());
        author.setBirthDate(updatedAuthor.getBirthDate());
        author.setBiography(updatedAuthor.getBiography());
        author.setCountry(updatedAuthor.getCountry());

        // Email update check
        if (updatedAuthor.getEmail() != null && !updatedAuthor.getEmail().equals(author.getEmail())) {
            Author existingWithEmail = authorRepository.findByEmail(updatedAuthor.getEmail());
            if (existingWithEmail != null) {
                return Response.status(Response.Status.CONFLICT)
                    .entity("Another author exists with email: " + updatedAuthor.getEmail())
                    .build();
            }
            author.setEmail(updatedAuthor.getEmail());
        }

        LOG.infof("Author updated: %d", id);
        return Response.ok(author).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response deleteAuthor(@PathParam("id") Long id) {
        LOG.infof("Deleting author: %d", id);

        boolean deleted = authorRepository.deleteById(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Author not found with id: " + id)
                .build();
        }

        LOG.infof("Author deleted: %d", id);
        return Response.noContent().build();
    }
}
