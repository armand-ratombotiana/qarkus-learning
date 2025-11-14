package com.learning.resource;

import com.learning.dto.PagedResponse;
import com.learning.dto.UserCreateRequest;
import com.learning.dto.UserUpdateRequest;
import com.learning.model.User;
import com.learning.service.UserService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

/**
 * REST API for User Management
 */
@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "User Management", description = "Operations for managing users")
public class UserResource {

    @Inject
    UserService userService;

    @POST
    @Operation(summary = "Create a new user", description = "Creates a new user with the provided information")
    @APIResponse(responseCode = "201", description = "User created successfully")
    @APIResponse(responseCode = "409", description = "User already exists")
    @APIResponse(responseCode = "422", description = "Validation failed")
    public Response createUser(@Valid UserCreateRequest request) {
        User user = userService.createUser(request);
        return Response.status(Response.Status.CREATED).entity(user).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieves a user by their unique identifier")
    @APIResponse(responseCode = "200", description = "User found")
    @APIResponse(responseCode = "404", description = "User not found")
    public User getUserById(
        @Parameter(description = "User ID", required = true)
        @PathParam("id") Long id
    ) {
        return userService.getUserById(id);
    }

    @GET
    @Path("/username/{username}")
    @Operation(summary = "Get user by username", description = "Retrieves a user by their username")
    @APIResponse(responseCode = "200", description = "User found")
    @APIResponse(responseCode = "404", description = "User not found")
    public User getUserByUsername(
        @Parameter(description = "Username", required = true)
        @PathParam("username") String username
    ) {
        return userService.getUserByUsername(username);
    }

    @GET
    @Operation(summary = "Get all users", description = "Retrieves all users or a paginated list")
    @APIResponse(responseCode = "200", description = "Users retrieved successfully")
    public Response getAllUsers(
        @Parameter(description = "Page number (0-indexed)")
        @QueryParam("page") @DefaultValue("-1") int page,

        @Parameter(description = "Page size")
        @QueryParam("size") @DefaultValue("10") int size,

        @Parameter(description = "Filter by role")
        @QueryParam("role") String role,

        @Parameter(description = "Filter by status")
        @QueryParam("status") String status,

        @Parameter(description = "Search by name")
        @QueryParam("name") String name
    ) {
        // Handle filtering
        if (role != null) {
            List<User> users = userService.getUsersByRole(role);
            return Response.ok(users).build();
        }

        if (status != null) {
            List<User> users = userService.getUsersByStatus(status);
            return Response.ok(users).build();
        }

        if (name != null) {
            List<User> users = userService.searchUsersByName(name);
            return Response.ok(users).build();
        }

        // Handle pagination
        if (page >= 0) {
            PagedResponse<User> pagedUsers = userService.getAllUsers(page, size);
            return Response.ok(pagedUsers).build();
        }

        // Return all users
        List<User> users = userService.getAllUsers();
        return Response.ok(users).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Update user", description = "Updates an existing user's information")
    @APIResponse(responseCode = "200", description = "User updated successfully")
    @APIResponse(responseCode = "404", description = "User not found")
    @APIResponse(responseCode = "422", description = "Validation failed")
    public User updateUser(
        @Parameter(description = "User ID", required = true)
        @PathParam("id") Long id,

        @Valid UserUpdateRequest request
    ) {
        return userService.updateUser(id, request);
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete user", description = "Deletes a user by their ID")
    @APIResponse(responseCode = "204", description = "User deleted successfully")
    @APIResponse(responseCode = "404", description = "User not found")
    public Response deleteUser(
        @Parameter(description = "User ID", required = true)
        @PathParam("id") Long id
    ) {
        userService.deleteUser(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/count")
    @Operation(summary = "Count users", description = "Returns the total number of users")
    @APIResponse(responseCode = "200", description = "Count retrieved successfully")
    public Response countUsers() {
        long count = userService.countUsers();
        return Response.ok(count).build();
    }
}
