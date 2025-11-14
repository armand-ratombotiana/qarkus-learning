package com.learning.resource;

import com.learning.User;
import com.learning.service.UserService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.List;

/**
 * REST resource demonstrating dependency injection
 */
@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    private static final Logger LOG = Logger.getLogger(UserResource.class);

    private final UserService userService;

    /**
     * Constructor injection (recommended)
     */
    @Inject
    public UserResource(UserService userService) {
        this.userService = userService;
        LOG.info("UserResource created with constructor injection");
    }

    @GET
    public List<User> getAllUsers() {
        LOG.info("GET /api/users");
        return userService.getAllUsers();
    }

    @GET
    @Path("/{id}")
    public Response getUserById(@PathParam("id") Long id) {
        LOG.infof("GET /api/users/%d", id);
        return userService.getUserById(id)
                .map(user -> Response.ok(user).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @GET
    @Path("/username/{username}")
    public Response getUserByUsername(@PathParam("username") String username) {
        LOG.infof("GET /api/users/username/%s", username);
        return userService.getUserByUsername(username)
                .map(user -> Response.ok(user).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response createUser(User user) {
        LOG.infof("POST /api/users: %s", user.getUsername());
        User created = userService.createUser(user);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteUser(@PathParam("id") Long id) {
        LOG.infof("DELETE /api/users/%d", id);
        userService.deleteUser(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/count")
    @Produces(MediaType.TEXT_PLAIN)
    public long countUsers() {
        return userService.countUsers();
    }
}
