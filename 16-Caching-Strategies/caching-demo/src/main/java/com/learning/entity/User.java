package com.learning.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User extends PanacheEntity {

    @NotBlank(message = "Username is required")
    @Column(nullable = false, unique = true)
    public String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(nullable = false, unique = true)
    public String email;

    @NotBlank(message = "Full name is required")
    @Column(name = "full_name", nullable = false)
    public String fullName;

    @Column(name = "profile_image")
    public String profileImage;

    @Column(nullable = false)
    public Boolean active = true;

    @Column(name = "last_login")
    public LocalDateTime lastLogin;

    @Column(name = "login_count")
    public Long loginCount = 0L;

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
    public static User findByUsername(String username) {
        return find("username", username).firstResult();
    }

    public static User findByEmail(String email) {
        return find("email", email).firstResult();
    }

    public static java.util.List<User> findActive() {
        return list("active", true);
    }
}