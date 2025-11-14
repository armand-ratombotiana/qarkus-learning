package com.learning.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * PublicResource provides public endpoints that don't require authentication.
 */
@Path("/api/public")
@Produces(MediaType.APPLICATION_JSON)
public class PublicResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(PublicResource.class);

    /**
     * Public endpoint that returns information about the API.
     *
     * @return a Response with API information
     */
    @GET
    @Path("/info")
    public Response getInfo() {
        LOGGER.info("Public info endpoint accessed");
        return Response.ok("{" +
                "\"name\": \"Secure API with JWT\"," +
                "\"version\": \"1.0.0\"," +
                "\"description\": \"A secure REST API with JWT authentication\"," +
                "\"authentication\": \"JWT Bearer Token\"" +
                "}").build();
    }

    /**
     * Public endpoint that returns available endpoints.
     *
     * @return a Response with endpoint information
     */
    @GET
    @Path("/endpoints")
    public Response getEndpoints() {
        LOGGER.info("Public endpoints endpoint accessed");
        return Response.ok("{" +
                "\"public\": [" +
                "  {\"method\": \"GET\", \"path\": \"/api/public/info\", \"description\": \"Get API information\"}," +
                "  {\"method\": \"GET\", \"path\": \"/api/public/endpoints\", \"description\": \"Get available endpoints\"}," +
                "  {\"method\": \"POST\", \"path\": \"/api/auth/login\", \"description\": \"Login and get JWT token\"}" +
                "]," +
                "\"protected\": [" +
                "  {\"method\": \"GET\", \"path\": \"/api/user/profile\", \"description\": \"Get user profile (requires USER role)\"}," +
                "  {\"method\": \"GET\", \"path\": \"/api/admin/users\", \"description\": \"Get all users (requires ADMIN role)\"}" +
                "]" +
                "}").build();
    }

    /**
     * Health check endpoint.
     *
     * @return a Response with health status
     */
    @GET
    @Path("/health")
    public Response health() {
        LOGGER.info("Public health endpoint accessed");
        return Response.ok("{\"status\": \"UP\", \"service\": \"public-service\"}").build();
    }
}