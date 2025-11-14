package com.learning.service;

import com.learning.model.RateLimitInfo;
import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.value.ValueCommands;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.time.Instant;

@ApplicationScoped
public class RateLimitService {

    private static final Logger LOG = Logger.getLogger(RateLimitService.class);
    private static final String RATE_LIMIT_PREFIX = "ratelimit:";

    @Inject
    RedisDataSource redisDataSource;

    @ConfigProperty(name = "rate.limit.enabled", defaultValue = "true")
    boolean rateLimitEnabled;

    @ConfigProperty(name = "rate.limit.default.requests", defaultValue = "60")
    long defaultRequests;

    @ConfigProperty(name = "rate.limit.default.window", defaultValue = "60")
    long defaultWindow;

    private ValueCommands<String, String> valueCommands;

    @jakarta.annotation.PostConstruct
    void init() {
        valueCommands = redisDataSource.value(String.class);
    }

    /**
     * Token Bucket Algorithm
     * Check if request is allowed based on rate limit
     */
    public RateLimitInfo checkRateLimit(String identifier, long maxRequests, long windowSeconds) {
        if (!rateLimitEnabled) {
            return RateLimitInfo.allowed(identifier, maxRequests, maxRequests, 0);
        }

        String key = RATE_LIMIT_PREFIX + identifier;
        long now = Instant.now().getEpochSecond();
        long windowStart = now - windowSeconds;

        try {
            // Get current count
            String countStr = valueCommands.get(key);
            long currentCount = countStr != null ? Long.parseLong(countStr) : 0;

            // Get window start time
            String windowKey = key + ":window";
            String windowStartStr = valueCommands.get(windowKey);
            long storedWindowStart = windowStartStr != null ? Long.parseLong(windowStartStr) : now;

            // Check if we're in a new window
            if (now >= storedWindowStart + windowSeconds) {
                // Reset counter for new window
                currentCount = 0;
                storedWindowStart = now;
                valueCommands.set(windowKey, String.valueOf(storedWindowStart));
                redisDataSource.key().expire(windowKey, windowSeconds);
            }

            // Check if limit exceeded
            if (currentCount >= maxRequests) {
                long resetTime = storedWindowStart + windowSeconds;
                LOG.warnf("Rate limit exceeded for %s: %d/%d", identifier, currentCount, maxRequests);
                return RateLimitInfo.denied(identifier, maxRequests, resetTime);
            }

            // Increment counter
            currentCount++;
            valueCommands.set(key, String.valueOf(currentCount));
            redisDataSource.key().expire(key, windowSeconds);

            long remaining = maxRequests - currentCount;
            long resetTime = storedWindowStart + windowSeconds;

            LOG.debugf("Rate limit check for %s: %d/%d (remaining: %d)", 
                      identifier, currentCount, maxRequests, remaining);

            return RateLimitInfo.allowed(identifier, maxRequests, remaining, resetTime);

        } catch (Exception e) {
            LOG.errorf(e, "Error checking rate limit for %s", identifier);
            // Fail open - allow request if Redis is down
            return RateLimitInfo.allowed(identifier, maxRequests, maxRequests, 0);
        }
    }

    /**
     * Check rate limit with default configuration
     */
    public RateLimitInfo checkRateLimit(String identifier) {
        return checkRateLimit(identifier, defaultRequests, defaultWindow);
    }

    /**
     * Check rate limit by IP address
     */
    public RateLimitInfo checkRateLimitByIP(String ipAddress, long maxRequests, long windowSeconds) {
        return checkRateLimit("ip:" + ipAddress, maxRequests, windowSeconds);
    }

    /**
     * Check rate limit by user ID
     */
    public RateLimitInfo checkRateLimitByUser(String userId, long maxRequests, long windowSeconds) {
        return checkRateLimit("user:" + userId, maxRequests, windowSeconds);
    }

    /**
     * Check rate limit by API key
     */
    public RateLimitInfo checkRateLimitByApiKey(String apiKey, long maxRequests, long windowSeconds) {
        return checkRateLimit("apikey:" + apiKey, maxRequests, windowSeconds);
    }

    /**
     * Reset rate limit for identifier
     */
    public void resetRateLimit(String identifier) {
        String key = RATE_LIMIT_PREFIX + identifier;
        String windowKey = key + ":window";
        
        redisDataSource.key().del(key);
        redisDataSource.key().del(windowKey);
        
        LOG.infof("Rate limit reset for %s", identifier);
    }

    /**
     * Get current rate limit status
     */
    public RateLimitInfo getRateLimitStatus(String identifier, long maxRequests, long windowSeconds) {
        String key = RATE_LIMIT_PREFIX + identifier;
        
        try {
            String countStr = valueCommands.get(key);
            long currentCount = countStr != null ? Long.parseLong(countStr) : 0;

            String windowKey = key + ":window";
            String windowStartStr = valueCommands.get(windowKey);
            long windowStart = windowStartStr != null ? Long.parseLong(windowStartStr) : Instant.now().getEpochSecond();

            long remaining = Math.max(0, maxRequests - currentCount);
            long resetTime = windowStart + windowSeconds;
            boolean allowed = currentCount < maxRequests;

            return new RateLimitInfo(identifier, maxRequests, remaining, resetTime, allowed);

        } catch (Exception e) {
            LOG.errorf(e, "Error getting rate limit status for %s", identifier);
            return RateLimitInfo.allowed(identifier, maxRequests, maxRequests, 0);
        }
    }

    /**
     * Increment rate limit counter without checking
     */
    public void incrementCounter(String identifier, long windowSeconds) {
        String key = RATE_LIMIT_PREFIX + identifier;
        
        try {
            String countStr = valueCommands.get(key);
            long currentCount = countStr != null ? Long.parseLong(countStr) : 0;
            currentCount++;
            
            valueCommands.set(key, String.valueOf(currentCount));
            redisDataSource.key().expire(key, windowSeconds);
            
        } catch (Exception e) {
            LOG.errorf(e, "Error incrementing counter for %s", identifier);
        }
    }
}