package com.learning;

import java.time.Instant;

/**
 * Simple POJO for JSON responses
 */
public class Greeting {

    private String message;
    private String timestamp;

    // Default constructor for JSON deserialization
    public Greeting() {
    }

    public Greeting(String message) {
        this.message = message;
        this.timestamp = Instant.now().toString();
    }

    public Greeting(String message, String timestamp) {
        this.message = message;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "Greeting{" +
                "message='" + message + '\'' +
                ", timestamp='" + timestamp + '\'' +
                '}';
    }
}
