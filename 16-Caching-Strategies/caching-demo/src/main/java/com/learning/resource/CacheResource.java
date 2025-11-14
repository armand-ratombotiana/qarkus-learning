package com.learning.resource;

import com.learning.service.RedisCacheService;
import io.quarkus.cache.CacheManager;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Path("/api/cache")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CacheResource {

    private static final Logger LOG = Logger.getLogger(CacheResource.class);

    @Inject
    CacheManager cacheManager;

    @Inject
    RedisCacheService redisCacheService;

    /**
     * Get cache statistics
     */
    @GET
    @Path("/stats")
    public Response getCacheStats() {
        LOG.info("GET /api/cache/stats");
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("cacheNames", cacheManager.getCacheNames());
        stats.put("cacheCount", cacheManager.getCacheNames().size());
        
        return Response.ok(stats).build();
    }

    /**
     * Clear all caches
     */
    @POST
    @Path("/clear-all")
    public Response clearAllCaches() {
        LOG.info("POST /api/cache/clear-all");
        
        cacheManager.getCacheNames().forEach(cacheName -> {
            cacheManager.getCache(cacheName).ifPresent(cache -> {
                cache.invalidateAll().await().indefinitely();
                LOG.infof("Cleared cache: %s", cacheName);
            });
        });
        
        return Response.ok().entity("All caches cleared successfully").build();
    }

    /**
     * Clear specific cache
     */
    @POST
    @Path("/clear/{cacheName}")
    public Response clearCache(@PathParam("cacheName") String cacheName) {
        LOG.infof("POST /api/cache/clear/%s", cacheName);
        
        Optional<io.quarkus.cache.Cache> cache = cacheManager.getCache(cacheName);
        if (cache.isPresent()) {
            cache.get().invalidateAll().await().indefinitely();
            return Response.ok().entity("Cache cleared: " + cacheName).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity("Cache not found: " + cacheName)
                .build();
    }

    /**
     * Redis: Set value
     */
    @POST
    @Path("/redis/set")
    public Response setRedisValue(
            @QueryParam("key") String key,
            @QueryParam("value") String value,
            @QueryParam("ttl") @DefaultValue("300") Long ttlSeconds) {
        LOG.infof("POST /api/cache/redis/set?key=%s", key);
        
        redisCacheService.set(key, value, Duration.ofSeconds(ttlSeconds));
        
        return Response.ok().entity("Value set in Redis").build();
    }

    /**
     * Redis: Get value
     */
    @GET
    @Path("/redis/get/{key}")
    public Response getRedisValue(@PathParam("key") String key) {
        LOG.infof("GET /api/cache/redis/get/%s", key);
        
        Optional<String> value = redisCacheService.get(key);
        
        if (value.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("key", key);
            response.put("value", value.get());
            response.put("ttl", redisCacheService.getTTL(key));
            return Response.ok(response).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity("Key not found: " + key)
                .build();
    }

    /**
     * Redis: Delete value
     */
    @DELETE
    @Path("/redis/delete/{key}")
    public Response deleteRedisValue(@PathParam("key") String key) {
        LOG.infof("DELETE /api/cache/redis/delete/%s", key);
        
        redisCacheService.delete(key);
        
        return Response.ok().entity("Key deleted from Redis").build();
    }

    /**
     * Redis: Check if key exists
     */
    @GET
    @Path("/redis/exists/{key}")
    public Response checkRedisKey(@PathParam("key") String key) {
        LOG.infof("GET /api/cache/redis/exists/%s", key);
        
        boolean exists = redisCacheService.exists(key);
        
        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("exists", exists);
        
        return Response.ok(response).build();
    }

    /**
     * Redis: Increment counter
     */
    @POST
    @Path("/redis/increment/{key}")
    public Response incrementRedisCounter(@PathParam("key") String key) {
        LOG.infof("POST /api/cache/redis/increment/%s", key);
        
        Long value = redisCacheService.increment(key);
        
        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("value", value);
        
        return Response.ok(response).build();
    }

    /**
     * Redis: Decrement counter
     */
    @POST
    @Path("/redis/decrement/{key}")
    public Response decrementRedisCounter(@PathParam("key") String key) {
        LOG.infof("POST /api/cache/redis/decrement/%s", key);
        
        Long value = redisCacheService.decrement(key);
        
        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("value", value);
        
        return Response.ok(response).build();
    }

    /**
     * Redis: Clear all keys matching pattern
     */
    @POST
    @Path("/redis/clear-pattern")
    public Response clearRedisPattern(@QueryParam("pattern") String pattern) {
        LOG.infof("POST /api/cache/redis/clear-pattern?pattern=%s", pattern);
        
        redisCacheService.clearPattern(pattern);
        
        return Response.ok().entity("Keys cleared matching pattern: " + pattern).build();
    }
}