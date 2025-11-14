package com.learning.service;

import com.learning.entity.Task;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import io.quarkus.hibernate.reactive.panache.Panache;

import java.util.List;

/**
 * CDI service wrapping reactive Task operations but relying on the
 * Task entity's static Panache methods. This avoids referencing
 * repository-specific types and keeps the API simple for injection.
 */
@ApplicationScoped
public class TaskService {

    public Uni<Task> findById(Long id) {
        return Task.findByIdAsync(id);
    }

    public Uni<List<Task>> findAll() {
        return Task.findAllAsync();
    }

    public Uni<List<Task>> findByCompleted(boolean completed) {
        return Task.findByCompleted(completed);
    }

    public Uni<List<Task>> findByPriority(String priority) {
        return Task.findByPriority(priority);
    }

    public Uni<Task> create(Task task) {
        return Panache.withTransaction(task::persist)
                .replaceWith(task);
    }

    public Uni<Boolean> delete(Long id) {
        return Panache.withTransaction(() ->
                Task.findByIdAsync(id)
                        .onItem().ifNotNull().transformToUni(t -> t.delete().replaceWith(true))
                        .onItem().ifNull().continueWith(false)
        );
    }

}
