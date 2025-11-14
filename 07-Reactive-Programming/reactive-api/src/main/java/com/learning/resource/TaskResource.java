package com.learning.resource;

import com.learning.entity.Task;
import io.quarkus.hibernate.reactive.panache.Panache;
import io.smallrye.mutiny.Uni;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.List;

/**
 * Reactive REST API demonstrating Mutiny Uni
 */
@Path("/api/tasks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TaskResource {

    private static final Logger LOG = Logger.getLogger(TaskResource.class);

    @GET
    public Uni<List<Task>> getAllTasks() {
        LOG.info("Fetching all tasks (reactive)");
        return Task.findAllAsync();
    }

    @GET
    @Path("/{id}")
    public Uni<Response> getTaskById(@PathParam("id") Long id) {
        LOG.infof("Fetching task by id: %d (reactive)", id);
        return Task.findByIdAsync(id)
            .onItem().transform(task -> {
                if (task == null) {
                    return Response.status(Response.Status.NOT_FOUND)
                        .entity("Task not found with id: " + id)
                        .build();
                }
                return Response.ok(task).build();
            });
    }

    @GET
    @Path("/completed")
    public Uni<List<Task>> getCompletedTasks() {
        LOG.info("Fetching completed tasks");
        return Task.findByCompleted(true);
    }

    @GET
    @Path("/pending")
    public Uni<List<Task>> getPendingTasks() {
        LOG.info("Fetching pending tasks");
        return Task.findByCompleted(false);
    }

    @GET
    @Path("/priority/{priority}")
    public Uni<List<Task>> getTasksByPriority(@PathParam("priority") String priority) {
        LOG.infof("Fetching tasks with priority: %s", priority);
        return Task.findByPriority(priority);
    }

    @GET
    @Path("/search")
    public Uni<List<Task>> searchTasks(@QueryParam("title") String title) {
        LOG.infof("Searching tasks with title: %s", title);
        if (title == null || title.trim().isEmpty()) {
            return Task.findAllAsync();
        }
        return Task.searchByTitle(title);
    }

    @GET
    @Path("/count")
    public Uni<Long> countTasks() {
        LOG.info("Counting all tasks");
        return Task.count();
    }

    @GET
    @Path("/count/completed")
    public Uni<Long> countCompletedTasks() {
        LOG.info("Counting completed tasks");
        return Task.countCompleted();
    }

    @POST
    public Uni<Response> createTask(@Valid Task task) {
        LOG.infof("Creating task: %s", task.title);
        return Panache.withTransaction(task::persist)
            .replaceWith(task)
            .onItem().transform(created -> {
                LOG.infof("Task created with id: %d", created.id);
                return Response.status(Response.Status.CREATED).entity(created).build();
            });
    }

    @PUT
    @Path("/{id}")
    public Uni<Response> updateTask(@PathParam("id") Long id, @Valid Task updatedTask) {
        LOG.infof("Updating task: %d", id);
        return Panache.withTransaction(() ->
            Task.<Task>findByIdAsync(id)
                .onItem().ifNotNull().transform(task -> {
                    task.title = updatedTask.title;
                    task.description = updatedTask.description;
                    task.completed = updatedTask.completed;
                    task.priority = updatedTask.priority;
                    return task;
                })
        ).onItem().ifNotNull().transform(task -> {
            LOG.infof("Task updated: %d", id);
            return Response.ok(task).build();
        }).onItem().ifNull().continueWith(
            Response.status(Response.Status.NOT_FOUND)
                .entity("Task not found with id: " + id)
                .build()
        );
    }

    @PATCH
    @Path("/{id}/complete")
    public Uni<Response> completeTask(@PathParam("id") Long id) {
        LOG.infof("Completing task: %d", id);
        return Panache.withTransaction(() ->
            Task.<Task>findByIdAsync(id)
                .onItem().ifNotNull().transform(task -> {
                    task.completed = true;
                    return task;
                })
        ).onItem().ifNotNull().transform(task ->
            Response.ok(task).build()
        ).onItem().ifNull().continueWith(
            Response.status(Response.Status.NOT_FOUND)
                .entity("Task not found with id: " + id)
                .build()
        );
    }

    @DELETE
    @Path("/{id}")
    public Uni<Response> deleteTask(@PathParam("id") Long id) {
        LOG.infof("Deleting task: %d", id);
        return Panache.withTransaction(() ->
            Task.findByIdAsync(id)
                .onItem().ifNotNull().transformToUni(task ->
                    task.delete().replaceWith(true)
                )
                .onItem().ifNull().continueWith(false)
        ).onItem().transform(deleted -> {
            if (deleted) {
                LOG.infof("Task deleted: %d", id);
                return Response.noContent().build();
            }
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Task not found with id: " + id)
                .build();
        });
    }
}
