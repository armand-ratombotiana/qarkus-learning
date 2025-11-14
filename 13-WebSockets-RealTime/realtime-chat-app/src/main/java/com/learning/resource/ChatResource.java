package com.learning.resource;

import com.learning.service.ConnectionService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * REST resource for chat room management.
 */
@Path("/api/chat")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ChatResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatResource.class);

    @Inject
    ConnectionService connectionService;

    /**
     * Gets all active chat rooms.
     *
     * @return list of rooms
     */
    @GET
    @Path("/rooms")
    public Response getRooms() {
        var rooms = connectionService.getActiveRooms();

        LOGGER.debug("Retrieved {} active rooms", rooms.size());

        return Response.ok(Map.of(
                "rooms", rooms,
                "totalRooms", rooms.size()
        )).build();
    }

    /**
     * Gets details about a specific room.
     *
     * @param room room name
     * @return room details
     */
    @GET
    @Path("/rooms/{room}")
    public Response getRoomDetails(@PathParam("room") String room) {
        if (!connectionService.roomExists(room)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "Room not found: " + room))
                    .build();
        }

        var users = connectionService.getUsersInRoom(room);
        int connectionCount = connectionService.getRoomConnectionCount(room);

        LOGGER.debug("Room '{}' has {} connections", room, connectionCount);

        return Response.ok(Map.of(
                "room", room,
                "users", users,
                "connectionCount", connectionCount
        )).build();
    }

    /**
     * Gets statistics about all connections.
     *
     * @return connection statistics
     */
    @GET
    @Path("/stats")
    public Response getStatistics() {
        var stats = connectionService.getStatistics();

        LOGGER.debug("Retrieved connection statistics: {}", stats);

        return Response.ok(stats).build();
    }

    /**
     * Gets total number of active connections.
     *
     * @return connection count
     */
    @GET
    @Path("/connections/count")
    public Response getConnectionCount() {
        int count = connectionService.getTotalConnections();

        return Response.ok(Map.of(
                "totalConnections", count
        )).build();
    }

    /**
     * Checks if a room exists.
     *
     * @param room room name
     * @return room existence status
     */
    @GET
    @Path("/rooms/{room}/exists")
    public Response roomExists(@PathParam("room") String room) {
        boolean exists = connectionService.roomExists(room);

        return Response.ok(Map.of(
                "room", room,
                "exists", exists
        )).build();
    }

    /**
     * Health check endpoint.
     *
     * @return health status
     */
    @GET
    @Path("/health")
    public Response health() {
        return Response.ok(Map.of(
                "status", "UP",
                "service", "chat",
                "timestamp", System.currentTimeMillis()
        )).build();
    }
}
