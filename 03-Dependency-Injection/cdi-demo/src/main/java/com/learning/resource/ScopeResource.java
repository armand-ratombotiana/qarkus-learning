package com.learning.resource;

import com.learning.producer.RequestScopedBean;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.HashMap;
import java.util.Map;

/**
 * Resource demonstrating bean scopes
 */
@Path("/api/scope")
@Produces(MediaType.APPLICATION_JSON)
public class ScopeResource {

    @Inject
    RequestScopedBean requestScopedBean;

    @GET
    @Path("/request")
    public Map<String, Object> getRequestScope() {
        Map<String, Object> response = new HashMap<>();
        response.put("requestId", requestScopedBean.getRequestId());
        response.put("createdAt", requestScopedBean.getCreatedAt().toString());
        response.put("scope", "REQUEST_SCOPED");
        response.put("note", "New instance per HTTP request");

        return response;
    }
}
