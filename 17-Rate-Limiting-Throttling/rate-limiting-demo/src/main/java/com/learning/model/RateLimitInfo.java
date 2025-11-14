package com.learning.model;

import java.time.Instant;

public class RateLimitInfo {

    public String key;
    public long limit;
    public long remaining;
    public long resetTime;
    public boolean allowed;
    public String retryAfter;

    public RateLimitInfo() {
    }

    public RateLimitInfo(String key, long limit, long remaining, long resetTime, boolean allowed) {
        this.key = key;
        this.limit = limit;
        this.remaining = remaining;
        this.resetTime = resetTime;
        this.allowed = allowed;
        this.retryAfter = calculateRetryAfter(resetTime);
    }

    private String calculateRetryAfter(long resetTime) {
        long now = Instant.now().getEpochSecond();
        long secondsUntilReset = resetTime - now;
        return secondsUntilReset > 0 ? secondsUntilReset + " seconds" : "0 seconds";
    }

    public static RateLimitInfo allowed(String key, long limit, long remaining, long resetTime) {
        return new RateLimitInfo(key, limit, remaining, resetTime, true);
    }

    public static RateLimitInfo denied(String key, long limit, long resetTime) {
        return new RateLimitInfo(key, limit, 0, resetTime, false);
    }
}