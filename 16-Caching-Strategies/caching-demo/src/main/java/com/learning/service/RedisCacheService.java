package com.learning.service;

import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.value.ValueCommands;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.time.Duration;
import java.util.Optional;

@ApplicationScoped
public class RedisCacheService {

    private static final Logger LOG = Logger.getLogger(RedisCacheService.class);

    @Inject
    RedisDataSource redisDataSource;

    private ValueCommands<String, String> valueCommands;

    @jakarta.annotation.PostConstruct
    void init() {
        valueCommands = redisDataSource.value(String.class);
    }

    /**
     * Set value in Redis cache with expiration
     */
    public void set(String key, String value, Duration expiration) {
        LOG.infof("Setting Redis cache: %s", key);
        valueCommands.setex(key, expiration.getSeconds(), value);
    }

    /**
     * Get value from Redis cache
     */
    public Optional<String> get(String key) {
        LOG.infof("Getting from Redis cache: %s", key);
        String value = valueCommands.get(key);
        return Optional.ofNullable(value);
    }

    /**
     * Delete value from Redis cache
     */
    public void delete(String key) {
        LOG.infof("Deleting from Redis cache: %s", key);
        redisDataSource.key().del(key);
    }

    /**
     * Check if key exists in Redis cache
     */
    public boolean exists(String key) {
        return redisDataSource.key().exists(key) > 0;
    }

    /**
     * Set value with no expiration
     */
    public void set(String key, String value) {
        LOG.infof("Setting Redis cache (no expiration): %s", key);
        valueCommands.set(key, value);
    }

    /**
     * Increment counter in Redis
     */
    public Long increment(String key) {
        LOG.infof("Incrementing Redis counter: %s", key);
        return valueCommands.incr(key);
    }

    /**
     * Decrement counter in Redis
     */
    public Long decrement(String key) {
        LOG.infof("Decrementing Redis counter: %s", key);
        return valueCommands.decr(key);
    }

    /**
     * Clear all keys matching pattern
     */
    public void clearPattern(String pattern) {
        LOG.infof("Clearing Redis keys matching pattern: %s", pattern);
        redisDataSource.key().keys(pattern).forEach(key -> redisDataSource.key().del(key));
    }

    /**
     * Get time to live for a key
     */
    public Long getTTL(String key) {
        return redisDataSource.key().ttl(key);
    }

    /**
     * Set expiration for existing key
     */
    public void expire(String key, Duration duration) {
        LOG.infof("Setting expiration for key %s: %d seconds", key, duration.getSeconds());
        redisDataSource.key().expire(key, duration.getSeconds());
    }
}