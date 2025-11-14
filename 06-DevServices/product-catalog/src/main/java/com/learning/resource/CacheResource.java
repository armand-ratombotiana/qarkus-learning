package com.learning.resource;

import com.learning.service.CacheService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.time.Duration;
import java.util.Map;

/**
 * Redis cache demonstration endpoint
 */
@Path("/api/cache")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CacheResource {

    private static final Logger LOG = Logger.getLogger(CacheResource.class);

    @Inject
    CacheService cacheService;

    @POST
    @Path("/{key}")
    @Consumes(MediaType.TEXT_PLAIN)
    public Response set(
        @PathParam("key") String key,
        @QueryParam("ttl") @DefaultValue("600") Long ttlSeconds,
        String value
    ) {
        LOG.infof("Setting cache: %s = %s (TTL: %ds)", key, value, ttlSeconds);
        cacheService.set(key, value, Duration.ofSeconds(ttlSeconds));
        return Response.ok(Map.of("message", "Cache set successfully", "key", key)).build();
    }

    @GET
    @Path("/{key}")
    public Response get(@PathParam("key") String key) {
        LOG.infof("Getting cache: %s", key);
        String value = cacheService.get(key);
        if (value == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("message", "Key not found in cache", "key", key))
                .build();
        }
        return Response.ok(Map.of("key", key, "value", value)).build();
    }

    @HEAD
    @Path("/{key}")
    public Response exists(@PathParam("key") String key) {
        boolean exists = cacheService.exists(key);
        if (exists) {
            return Response.ok().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @DELETE
    @Path("/{key}")
    public Response delete(@PathParam("key") String key) {
        LOG.infof("Deleting cache: %s", key);
        cacheService.delete(key);
        return Response.ok(Map.of("message", "Cache deleted successfully", "key", key)).build();
    }

    @POST
    @Path("/{key}/increment")
    public Response increment(@PathParam("key") String key) {
        LOG.infof("Incrementing cache: %s", key);
        long value = cacheService.increment(key);
        return Response.ok(Map.of("key", key, "value", value)).build();
    }

    @POST
    @Path("/{key}/decrement")
    public Response decrement(@PathParam("key") String key) {
        LOG.infof("Decrementing cache: %s", key);
        long value = cacheService.decrement(key);
        return Response.ok(Map.of("key", key, "value", value)).build();
    }

    @GET
    @Path("/stats/products")
    public Response getProductStats() {
        String created = cacheService.get("stats:products:created");
        String deleted = cacheService.get("stats:products:deleted");

        return Response.ok(Map.of(
            "created", created != null ? created : "0",
            "deleted", deleted != null ? deleted : "0"
        )).build();
    }
}
