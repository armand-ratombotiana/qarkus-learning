package com.learning.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.websocket.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service for managing WebSocket connections and rooms.
 */
@ApplicationScoped
public class ConnectionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConnectionService.class);

    // Map of session ID to username
    private final Map<String, String> sessionUsers = new ConcurrentHashMap<>();

    // Map of session ID to room name
    private final Map<String, String> sessionRooms = new ConcurrentHashMap<>();

    // Map of room name to set of session IDs
    private final Map<String, Set<String>> roomSessions = new ConcurrentHashMap<>();

    // Map of session ID to Session object
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    /**
     * Registers a new connection.
     *
     * @param session  WebSocket session
     * @param username username
     * @param room     room name
     */
    public void registerConnection(Session session, String username, String room) {
        String sessionId = session.getId();

        sessionUsers.put(sessionId, username);
        sessionRooms.put(sessionId, room);
        sessions.put(sessionId, session);

        roomSessions.computeIfAbsent(room, k -> ConcurrentHashMap.newKeySet())
                .add(sessionId);

        LOGGER.info("User '{}' connected to room '{}' with session ID: {}", username, room, sessionId);
    }

    /**
     * Unregisters a connection.
     *
     * @param sessionId session ID
     */
    public void unregisterConnection(String sessionId) {
        String username = sessionUsers.remove(sessionId);
        String room = sessionRooms.remove(sessionId);
        sessions.remove(sessionId);

        if (room != null) {
            Set<String> roomSessionSet = roomSessions.get(room);
            if (roomSessionSet != null) {
                roomSessionSet.remove(sessionId);
                if (roomSessionSet.isEmpty()) {
                    roomSessions.remove(room);
                }
            }
        }

        LOGGER.info("User '{}' disconnected from room '{}' with session ID: {}", username, room, sessionId);
    }

    /**
     * Gets username for a session.
     *
     * @param sessionId session ID
     * @return username or null
     */
    public String getUsername(String sessionId) {
        return sessionUsers.get(sessionId);
    }

    /**
     * Gets room for a session.
     *
     * @param sessionId session ID
     * @return room name or null
     */
    public String getRoom(String sessionId) {
        return sessionRooms.get(sessionId);
    }

    /**
     * Gets session by ID.
     *
     * @param sessionId session ID
     * @return Session or null
     */
    public Session getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    /**
     * Gets all sessions in a room.
     *
     * @param room room name
     * @return list of sessions
     */
    public List<Session> getSessionsInRoom(String room) {
        Set<String> sessionIds = roomSessions.get(room);
        if (sessionIds == null) {
            return Collections.emptyList();
        }

        return sessionIds.stream()
                .map(sessions::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Gets all usernames in a room.
     *
     * @param room room name
     * @return list of usernames
     */
    public List<String> getUsersInRoom(String room) {
        Set<String> sessionIds = roomSessions.get(room);
        if (sessionIds == null) {
            return Collections.emptyList();
        }

        return sessionIds.stream()
                .map(sessionUsers::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Gets total number of connections.
     *
     * @return connection count
     */
    public int getTotalConnections() {
        return sessions.size();
    }

    /**
     * Gets number of connections in a room.
     *
     * @param room room name
     * @return connection count
     */
    public int getRoomConnectionCount(String room) {
        Set<String> sessionIds = roomSessions.get(room);
        return sessionIds != null ? sessionIds.size() : 0;
    }

    /**
     * Gets all active rooms.
     *
     * @return list of room names
     */
    public List<String> getActiveRooms() {
        return new ArrayList<>(roomSessions.keySet());
    }

    /**
     * Gets statistics about connections.
     *
     * @return statistics map
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalConnections", getTotalConnections());
        stats.put("totalRooms", roomSessions.size());

        Map<String, Integer> roomStats = new HashMap<>();
        roomSessions.forEach((room, sessions) -> roomStats.put(room, sessions.size()));
        stats.put("roomConnections", roomStats);

        return stats;
    }

    /**
     * Checks if a session is active.
     *
     * @param sessionId session ID
     * @return true if active
     */
    public boolean isSessionActive(String sessionId) {
        return sessions.containsKey(sessionId);
    }

    /**
     * Checks if a room exists.
     *
     * @param room room name
     * @return true if room exists
     */
    public boolean roomExists(String room) {
        return roomSessions.containsKey(room);
    }
}
