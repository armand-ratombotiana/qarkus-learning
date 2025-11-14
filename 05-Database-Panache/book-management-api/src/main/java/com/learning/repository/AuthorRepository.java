package com.learning.repository;

import com.learning.entity.Author;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Author repository using Panache Repository pattern
 * Alternative to Active Record pattern
 */
@ApplicationScoped
public class AuthorRepository implements PanacheRepository<Author> {

    public Author findByEmail(String email) {
        return find("email", email).firstResult();
    }

    public List<Author> findByCountry(String country) {
        return list("country", country);
    }

    public List<Author> searchByName(String namePart) {
        return list("LOWER(name) LIKE LOWER(?1)", "%" + namePart + "%");
    }

    public long countByCountry(String country) {
        return count("country", country);
    }
}
