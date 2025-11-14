package com.learning.producer;

import jakarta.enterprise.context.RequestScoped;
import java.time.Instant;
import java.util.UUID;

/**
 * Request-scoped bean - new instance per HTTP request
 */
@RequestScoped
public class RequestScopedBean {

    private final String requestId;
    private final Instant createdAt;

    public RequestScopedBean() {
        this.requestId = UUID.randomUUID().toString();
        this.createdAt = Instant.now();
    }

    public String getRequestId() {
        return requestId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "RequestScopedBean{" +
                "requestId='" + requestId + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
