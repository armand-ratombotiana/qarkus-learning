package com.learning.service;

import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.value.ValueCommands;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.time.Duration;

/**
 * Redis caching service demonstrating DevServices
 */
@ApplicationScoped
public class CacheService {

    private static final Logger LOG = Logger.getLogger(CacheService.class);
    private static final Duration DEFAULT_TTL = Duration.ofMinutes(10);

    private final ValueCommands<String, String> cache;

    @Inject
    public CacheService(RedisDataSource redisDataSource) {
        this.cache = redisDataSource.value(String.class);
    }

    public void set(String key, String value) {
        LOG.infof("Setting cache: %s = %s", key, value);
        cache.set(key, value, new io.quarkus.redis.datasource.value.SetArgs().ex(DEFAULT_TTL));
    }

    public void set(String key, String value, Duration ttl) {
        LOG.infof("Setting cache with TTL %ds: %s = %s", ttl.getSeconds(), key, value);
        cache.set(key, value, new io.quarkus.redis.datasource.value.SetArgs().ex(ttl));
    }

    public String get(String key) {
        String value = cache.get(key);
        LOG.infof("Getting cache: %s = %s", key, value);
        return value;
    }

    public boolean exists(String key) {
        String value = cache.get(key);
        boolean exists = value != null;
        LOG.infof("Cache exists: %s = %b", key, exists);
        return exists;
    }

    public void delete(String key) {
        LOG.infof("Deleting cache: %s", key);
        cache.getdel(key);
    }

    public void clear() {
        LOG.warn("Clearing all cache (not implemented for safety)");
        // In production, be careful with clearing all cache
        // Use specific key patterns or prefixes
    }

    public long increment(String key) {
        LOG.infof("Incrementing cache: %s", key);
        return cache.incr(key);
    }

    public long decrement(String key) {
        LOG.infof("Decrementing cache: %s", key);
        return cache.decr(key);
    }
}
