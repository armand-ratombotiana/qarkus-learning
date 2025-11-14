package com.learning.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.model.ChatMessage;
import com.learning.service.ConnectionService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * WebSocket endpoint for chat functionality.
 */
@ServerEndpoint("/chat/{room}/{username}")
@ApplicationScoped
public class ChatWebSocket {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChatWebSocket.class);

    @Inject
    ConnectionService connectionService;

    @Inject
    ObjectMapper objectMapper;

    /**
     * Handles new WebSocket connections.
     *
     * @param session  WebSocket session
     * @param room     room name
     * @param username username
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("room") String room, @PathParam("username") String username) {
        try {
            LOGGER.info("New connection: username={}, room={}, sessionId={}", username, room, session.getId());

            // Register the connection
            connectionService.registerConnection(session, username, room);

            // Send join message to all users in the room
            ChatMessage joinMessage = ChatMessage.join(username, room);
            broadcastToRoom(room, joinMessage);

            // Send current user list to the new user
            sendUserList(session, room);

        } catch (Exception e) {
            LOGGER.error("Error in onOpen", e);
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, "Server error"));
            } catch (IOException ex) {
                LOGGER.error("Error closing session", ex);
            }
        }
    }

    /**
     * Handles incoming messages.
     *
     * @param session WebSocket session
     * @param message message content
     */
    @OnMessage
    public void onMessage(Session session, String message) {
        try {
            String sessionId = session.getId();
            String username = connectionService.getUsername(sessionId);
            String room = connectionService.getRoom(sessionId);

            if (username == null || room == null) {
                LOGGER.warn("Received message from unregistered session: {}", sessionId);
                return;
            }

            LOGGER.debug("Message from {}: {}", username, message);

            // Parse the message
            ChatMessage chatMessage;
            try {
                chatMessage = objectMapper.readValue(message, ChatMessage.class);
                // Override username and room from session data (prevent spoofing)
                chatMessage.setUsername(username);
                chatMessage.setRoom(room);
            } catch (Exception e) {
                // If parsing fails, create a simple chat message
                chatMessage = ChatMessage.chat(username, message, room);
            }

            // Broadcast to all users in the room
            broadcastToRoom(room, chatMessage);

        } catch (Exception e) {
            LOGGER.error("Error handling message", e);
            sendError(session, "Failed to process message");
        }
    }

    /**
     * Handles connection closure.
     *
     * @param session WebSocket session
     */
    @OnClose
    public void onClose(Session session) {
        try {
            String sessionId = session.getId();
            String username = connectionService.getUsername(sessionId);
            String room = connectionService.getRoom(sessionId);

            if (username != null && room != null) {
                LOGGER.info("Connection closed: username={}, room={}, sessionId={}", username, room, sessionId);

                // Unregister the connection
                connectionService.unregisterConnection(sessionId);

                // Send leave message to remaining users in the room
                ChatMessage leaveMessage = ChatMessage.leave(username, room);
                broadcastToRoom(room, leaveMessage);
            }
        } catch (Exception e) {
            LOGGER.error("Error in onClose", e);
        }
    }

    /**
     * Handles errors.
     *
     * @param session   WebSocket session
     * @param throwable error
     */
    @OnError
    public void onError(Session session, Throwable throwable) {
        String sessionId = session.getId();
        String username = connectionService.getUsername(sessionId);
        LOGGER.error("WebSocket error for user {}, session {}", username, sessionId, throwable);

        try {
            session.close(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, "Server error"));
        } catch (IOException e) {
            LOGGER.error("Error closing session after error", e);
        }
    }

    /**
     * Broadcasts a message to all users in a room.
     *
     * @param room    room name
     * @param message message to broadcast
     */
    private void broadcastToRoom(String room, ChatMessage message) {
        try {
            String json = objectMapper.writeValueAsString(message);

            connectionService.getSessionsInRoom(room).forEach(session -> {
                if (session.isOpen()) {
                    session.getAsyncRemote().sendText(json, result -> {
                        if (!result.isOK()) {
                            LOGGER.error("Failed to send message to session {}: {}",
                                    session.getId(), result.getException());
                        }
                    });
                }
            });

            LOGGER.debug("Broadcasted message to room '{}': {}", room, message);

        } catch (Exception e) {
            LOGGER.error("Error broadcasting message to room: {}", room, e);
        }
    }

    /**
     * Sends the current user list to a specific session.
     *
     * @param session WebSocket session
     * @param room    room name
     */
    private void sendUserList(Session session, String room) {
        try {
            var users = connectionService.getUsersInRoom(room);
            ChatMessage userListMessage = ChatMessage.system(
                    "Users in room: " + String.join(", ", users),
                    room
            );

            String json = objectMapper.writeValueAsString(userListMessage);
            session.getAsyncRemote().sendText(json);

        } catch (Exception e) {
            LOGGER.error("Error sending user list", e);
        }
    }

    /**
     * Sends an error message to a specific session.
     *
     * @param session WebSocket session
     * @param error   error message
     */
    private void sendError(Session session, String error) {
        try {
            String room = connectionService.getRoom(session.getId());
            ChatMessage errorMessage = ChatMessage.system("Error: " + error, room);
            String json = objectMapper.writeValueAsString(errorMessage);
            session.getAsyncRemote().sendText(json);
        } catch (Exception e) {
            LOGGER.error("Error sending error message", e);
        }
    }
}
