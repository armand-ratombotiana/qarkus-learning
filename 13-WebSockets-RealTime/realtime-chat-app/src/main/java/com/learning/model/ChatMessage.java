package com.learning.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Model representing a chat message.
 */
public class ChatMessage {

    @NotBlank(message = "Username is required")
    @Size(min = 2, max = 50, message = "Username must be between 2 and 50 characters")
    private String username;

    @NotBlank(message = "Content is required")
    @Size(min = 1, max = 1000, message = "Content must be between 1 and 1000 characters")
    private String content;

    private String room;

    private MessageType type;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    public enum MessageType {
        CHAT,
        JOIN,
        LEAVE,
        SYSTEM
    }

    public ChatMessage() {
        this.timestamp = LocalDateTime.now();
        this.type = MessageType.CHAT;
    }

    public ChatMessage(String username, String content, String room, MessageType type) {
        this.username = username;
        this.content = content;
        this.room = room;
        this.type = type;
        this.timestamp = LocalDateTime.now();
    }

    // Static factory methods
    public static ChatMessage chat(String username, String content, String room) {
        return new ChatMessage(username, content, room, MessageType.CHAT);
    }

    public static ChatMessage join(String username, String room) {
        return new ChatMessage(username, username + " joined the room", room, MessageType.JOIN);
    }

    public static ChatMessage leave(String username, String room) {
        return new ChatMessage(username, username + " left the room", room, MessageType.LEAVE);
    }

    public static ChatMessage system(String content, String room) {
        return new ChatMessage("System", content, room, MessageType.SYSTEM);
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "ChatMessage{" +
                "username='" + username + '\'' +
                ", content='" + content + '\'' +
                ", room='" + room + '\'' +
                ", type=" + type +
                ", timestamp=" + timestamp +
                '}';
    }
}
