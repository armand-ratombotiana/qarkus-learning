package com.learning.resource;

import com.learning.qualifier.Premium;
import com.learning.service.GreetingService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.logging.Logger;

/**
 * Resource demonstrating qualifiers
 */
@Path("/api/greetings")
@Produces(MediaType.TEXT_PLAIN)
public class GreetingResource {

    private static final Logger LOG = Logger.getLogger(GreetingResource.class);

    @Inject
    GreetingService standardGreeting;

    @Inject
    @Premium
    GreetingService premiumGreeting;

    @GET
    @Path("/standard/{name}")
    public String standardGreeting(@PathParam("name") String name) {
        LOG.infof("Standard greeting for: %s", name);
        return standardGreeting.greet(name);
    }

    @GET
    @Path("/premium/{name}")
    public String premiumGreeting(@PathParam("name") String name) {
        LOG.infof("Premium greeting for: %s", name);
        return premiumGreeting.greet(name);
    }
}
