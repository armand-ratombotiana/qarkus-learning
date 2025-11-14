package com.learning;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.logging.Logger;

/**
 * REST endpoint demonstrating JSON responses
 */
@Path("/api/greetings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class JsonGreetingResource {

    private static final Logger LOG = Logger.getLogger(JsonGreetingResource.class);

    /**
     * Returns a JSON greeting
     */
    @GET
    public Greeting getGreeting() {
        LOG.info("JSON greeting endpoint called");
        return new Greeting("Hello from Quarkus!");
    }

    /**
     * Returns a JSON greeting with path parameter
     */
    @GET
    @Path("/{name}")
    public Greeting greet(@PathParam("name") String name) {
        LOG.infof("JSON greeting for: %s", name);
        return new Greeting("Hello, " + name + "!");
    }

    /**
     * Accepts and echoes JSON greeting
     */
    @POST
    public Greeting echo(Greeting greeting) {
        LOG.infof("Received greeting: %s", greeting);
        greeting.setMessage("Echo: " + greeting.getMessage());
        return greeting;
    }
}
