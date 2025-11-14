package com.learning;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.logging.Logger;

/**
 * Simple REST endpoint demonstrating Quarkus basics
 */
@Path("/hello")
@Produces(MediaType.TEXT_PLAIN)
public class GreetingResource {

    private static final Logger LOG = Logger.getLogger(GreetingResource.class);

    /**
     * Basic GET endpoint
     */
    @GET
    public String hello() {
        LOG.info("Hello endpoint called");
        return "Hello from Quarkus!";
    }

    /**
     * GET with path parameter
     */
    @GET
    @Path("/{name}")
    public String greet(@PathParam("name") String name) {
        LOG.infof("Greeting %s", name);
        return "Hello, " + name + "!";
    }

    /**
     * GET with query parameters
     */
    @GET
    @Path("/greet")
    public String greetWithTitle(
            @QueryParam("name") @DefaultValue("Guest") String name,
            @QueryParam("title") String title) {

        LOG.infof("Greeting with title: %s %s", title, name);

        if (title != null && !title.isEmpty()) {
            return "Hello, " + title + " " + name + "!";
        }
        return "Hello, " + name + "!";
    }
}
