package com.learning.entity;

import io.quarkus.hibernate.reactive.panache.PanacheEntity;
import io.smallrye.mutiny.Uni;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Reactive Task entity using Panache and Mutiny
 */
@Entity
public class Task extends PanacheEntity {

    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    @Column(nullable = false, length = 200)
    public String title;

    @Size(max = 1000, message = "Description must be less than 1000 characters")
    @Column(length = 1000)
    public String description;

    @Column(nullable = false)
    public Boolean completed = false;

    @NotNull(message = "Priority is required")
    @Pattern(regexp = "LOW|MEDIUM|HIGH", message = "Priority must be LOW, MEDIUM, or HIGH")
    @Column(nullable = false, length = 10)
    public String priority;

    // Reactive custom finder methods returning Uni<T>
    public static Uni<Task> findByIdAsync(Long id) {
        return findById(id);
    }

    public static Uni<List<Task>> findAllAsync() {
        return listAll();
    }

    public static Uni<List<Task>> findByCompleted(boolean completed) {
        return list("completed", completed);
    }

    public static Uni<List<Task>> findByPriority(String priority) {
        return list("priority", priority);
    }

    public static Uni<List<Task>> searchByTitle(String titlePart) {
        return list("LOWER(title) LIKE LOWER(?1)", "%" + titlePart + "%");
    }

    public static Uni<Long> countCompleted() {
        return count("completed", true);
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", completed=" + completed +
                ", priority='" + priority + '\'' +
                '}';
    }
}
