# 🚀 Module 13: WebSockets & Real-Time Communication - Implementation Guide

## 📋 Overview

This guide covers real-time communication using WebSockets and Server-Sent Events (SSE) in Quarkus. You'll learn to build a chat application with room management, notifications, and connection tracking.

**Duration:** 6-8 hours
**Difficulty:** 🟡 Intermediate
**Prerequisites:** Modules 01-03 completed

---

## 🎯 What You'll Learn

- ✅ Build WebSocket endpoints for real-time chat
- ✅ Implement Server-Sent Events for notifications
- ✅ Manage connections and chat rooms
- ✅ Broadcast messages to multiple clients
- ✅ Track active users and sessions
- ✅ Handle WebSocket lifecycle events

---

## 📦 Project Structure

```
realtime-chat-app/
├── src/
│   ├── main/
│   │   ├── java/com/learning/
│   │   │   ├── model/
│   │   │   │   ├── ChatMessage.java         # Chat message model
│   │   │   │   └── Notification.java        # Notification model
│   │   │   ├── service/
│   │   │   │   └── ConnectionService.java   # Connection management
│   │   │   ├── websocket/
│   │   │   │   └── ChatWebSocket.java       # WebSocket endpoint
│   │   │   ├── sse/
│   │   │   │   └── NotificationBroadcaster.java # SSE broadcaster
│   │   │   └── resource/
│   │   │       ├── ChatResource.java        # Chat REST API
│   │   │       └── NotificationResource.java # Notification API
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/learning/
│           ├── ChatResourceTest.java
│           ├── NotificationResourceTest.java
│           └── ConnectionServiceTest.java
├── pom.xml
└── IMPLEMENTATION_GUIDE.md
```

---

## 🔧 Part 1: WebSocket Chat Implementation

### Step 1: Understanding the Architecture

**WebSocket Flow:**
```
Client                    Server
  |                         |
  |--- Connect WS ---------->| OnOpen: Register connection
  |<-- Welcome Message ------|
  |                         |
  |--- Send Message -------->| OnMessage: Process & broadcast
  |<-- Broadcast to Room ----|
  |                         |
  |--- Disconnect ---------->| OnClose: Unregister & notify
```

### Step 2: Chat Message Model

**Location:** [src/main/java/com/learning/model/ChatMessage.java](src/main/java/com/learning/model/ChatMessage.java)

**Key Features:**
- Message types: CHAT, JOIN, LEAVE, SYSTEM
- Validation with Jakarta Bean Validation
- Timestamp tracking
- Factory methods for easy creation

```java
// Create different types of messages
ChatMessage chat = ChatMessage.chat("john", "Hello!", "room1");
ChatMessage join = ChatMessage.join("john", "room1");
ChatMessage leave = ChatMessage.leave("john", "room1");
ChatMessage system = ChatMessage.system("Server restarting", "room1");
```

### Step 3: Connection Management

**Location:** [src/main/java/com/learning/service/ConnectionService.java](src/main/java/com/learning/service/ConnectionService.java:1)

**Features:**
- ✅ Track sessions by user and room
- ✅ Thread-safe with ConcurrentHashMap
- ✅ Room-based message routing
- ✅ Connection statistics
- ✅ Active user tracking

**Usage:**
```java
// Register new connection
connectionService.registerConnection(session, "john", "room1");

// Get users in a room
List<String> users = connectionService.getUsersInRoom("room1");

// Broadcast to room
List<Session> sessions = connectionService.getSessionsInRoom("room1");
sessions.forEach(s -> s.getAsyncRemote().sendText(message));
```

### Step 4: WebSocket Endpoint

**Location:** [src/main/java/com/learning/websocket/ChatWebSocket.java](src/main/java/com/learning/websocket/ChatWebSocket.java:1)

**Endpoint:** `ws://localhost:8080/chat/{room}/{username}`

**Lifecycle Methods:**

1. **@OnOpen** - New connection
   - Registers user with ConnectionService
   - Broadcasts join message
   - Sends current user list

2. **@OnMessage** - Incoming message
   - Validates sender identity
   - Broadcasts to room members
   - Supports JSON and plain text

3. **@OnClose** - Connection closed
   - Unregisters user
   - Broadcasts leave message
   - Cleans up resources

4. **@OnError** - Error handling
   - Logs errors
   - Closes problematic connections

---

## 📡 Part 2: Server-Sent Events (SSE)

### Step 1: Notification Model

**Location:** [src/main/java/com/learning/model/Notification.java](src/main/java/com/learning/model/Notification.java:1)

**Notification Types:**
- INFO - General information
- SUCCESS - Successful operations
- WARNING - Warning messages
- ERROR - Error notifications
- ALERT - Critical alerts

### Step 2: Notification Broadcaster

**Location:** [src/main/java/com/learning/sse/NotificationBroadcaster.java](src/main/java/com/learning/sse/NotificationBroadcaster.java:1)

**Features:**
- ✅ Global broadcast to all subscribers
- ✅ User-specific notification streams
- ✅ BroadcastProcessor for reactive streams
- ✅ Subscription management

**How It Works:**
```java
// Broadcast to all
broadcaster.broadcastToAll(notification);

// Send to specific user
broadcaster.sendToUser("user123", notification);

// Get user's notification stream
Multi<Notification> stream = broadcaster.getUserNotifications("user123");
```

### Step 3: SSE REST Endpoints

**Location:** [src/main/java/com/learning/resource/NotificationResource.java](src/main/java/com/learning/resource/NotificationResource.java:1)

**Endpoints:**

1. **Stream All Notifications**
   ```bash
   curl -N http://localhost:8080/api/notifications/stream/all
   ```

2. **Stream User Notifications**
   ```bash
   curl -N http://localhost:8080/api/notifications/stream/user/user123
   ```

3. **Stream with Heartbeat** (keeps connection alive)
   ```bash
   curl -N http://localhost:8080/api/notifications/stream/user/user123/keepalive
   ```

---

## 🌐 Part 3: REST API for Management

### Chat Resource

**Location:** [src/main/java/com/learning/resource/ChatResource.java](src/main/java/com/learning/resource/ChatResource.java:1)

**Endpoints:**

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/chat/rooms` | List all active rooms |
| GET | `/api/chat/rooms/{room}` | Get room details |
| GET | `/api/chat/stats` | Connection statistics |
| GET | `/api/chat/connections/count` | Total connections |
| GET | `/api/chat/rooms/{room}/exists` | Check if room exists |
| GET | `/api/chat/health` | Health check |

### Notification Resource

**Endpoints:**

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/notifications/stream/all` | SSE: All notifications |
| GET | `/api/notifications/stream/user/{userId}` | SSE: User notifications |
| POST | `/api/notifications/broadcast` | Broadcast notification |
| POST | `/api/notifications/send/{userId}` | Send to user |
| GET | `/api/notifications/stats` | Subscription stats |
| GET | `/api/notifications/subscription/{userId}` | Check subscription |

---

## 🧪 Part 4: Testing

### Running Tests

```bash
# Run all tests
./mvnw clean test

# Run specific test
./mvnw test -Dtest=ChatResourceTest

# Run with coverage
./mvnw clean verify
```

### Manual Testing

#### 1. Start the Application
```bash
./mvnw quarkus:dev
```

#### 2. Test WebSocket Connection

**Using wscat (install: `npm install -g wscat`):**
```bash
# Terminal 1 - User 1
wscat -c ws://localhost:8080/chat/room1/john

# Terminal 2 - User 2
wscat -c ws://localhost:8080/chat/room1/jane

# Send messages from either terminal
{"username": "john", "content": "Hello everyone!", "type": "CHAT"}
```

**Using JavaScript in Browser Console:**
```javascript
// Connect to WebSocket
const ws = new WebSocket('ws://localhost:8080/chat/room1/john');

// Handle messages
ws.onmessage = (event) => {
    const message = JSON.parse(event.data);
    console.log(`${message.username}: ${message.content}`);
};

// Send message
ws.send(JSON.stringify({
    username: 'john',
    content: 'Hello from browser!',
    type: 'CHAT'
}));
```

#### 3. Test SSE Notifications

**Using curl:**
```bash
# Subscribe to notifications (Terminal 1)
curl -N http://localhost:8080/api/notifications/stream/user/user123

# Send notification (Terminal 2)
curl -X POST http://localhost:8080/api/notifications/send/user123 \
  -H "Content-Type: application/json" \
  -d '{"title": "Welcome", "message": "Hello user!", "type": "INFO"}'
```

**Using JavaScript EventSource:**
```javascript
// Connect to SSE
const eventSource = new EventSource('http://localhost:8080/api/notifications/stream/user/user123');

// Handle notifications
eventSource.onmessage = (event) => {
    const notification = JSON.parse(event.data);
    console.log(`${notification.title}: ${notification.message}`);
};

// Error handling
eventSource.onerror = (error) => {
    console.error('SSE Error:', error);
};
```

#### 4. Test REST API

```bash
# Get all rooms
curl http://localhost:8080/api/chat/rooms

# Get room details
curl http://localhost:8080/api/chat/rooms/room1

# Get statistics
curl http://localhost:8080/api/chat/stats

# Broadcast notification
curl -X POST http://localhost:8080/api/notifications/broadcast \
  -H "Content-Type: application/json" \
  -d '{"title": "Announcement", "message": "System maintenance", "type": "WARNING"}'
```

---

## 📊 Part 5: Configuration

### Application Properties

**Location:** [src/main/resources/application.properties](src/main/resources/application.properties:1)

**Key Configurations:**

```properties
# WebSocket max frame size (1MB)
quarkus.websocket.max-frame-size=1048576

# Dispatch WebSocket messages to worker threads
quarkus.websocket.dispatch-to-worker=true

# Enable CORS for browser access
quarkus.http.cors=true
quarkus.http.cors.origins=*

# Jackson JSON configuration
quarkus.jackson.serialization-inclusion=non-null
quarkus.jackson.write-dates-as-timestamps=false
```

---

## 🎨 Part 6: Frontend Integration

### HTML5 WebSocket Client

```html
<!DOCTYPE html>
<html>
<head>
    <title>Chat Room</title>
</head>
<body>
    <div id="chat-container">
        <div id="messages"></div>
        <input type="text" id="message-input" placeholder="Type a message...">
        <button onclick="sendMessage()">Send</button>
    </div>

    <script>
        const username = prompt('Enter your username:');
        const room = 'lobby';
        const ws = new WebSocket(`ws://localhost:8080/chat/${room}/${username}`);

        ws.onmessage = (event) => {
            const message = JSON.parse(event.data);
            displayMessage(message);
        };

        function sendMessage() {
            const input = document.getElementById('message-input');
            const message = {
                username: username,
                content: input.value,
                room: room,
                type: 'CHAT'
            };
            ws.send(JSON.stringify(message));
            input.value = '';
        }

        function displayMessage(message) {
            const messagesDiv = document.getElementById('messages');
            const messageEl = document.createElement('div');
            messageEl.textContent = `[${message.timestamp}] ${message.username}: ${message.content}`;
            messagesDiv.appendChild(messageEl);
        }
    </script>
</body>
</html>
```

### React WebSocket Hook

```javascript
import { useEffect, useRef, useState } from 'react';

export const useWebSocket = (room, username) => {
    const [messages, setMessages] = useState([]);
    const [connected, setConnected] = useState(false);
    const ws = useRef(null);

    useEffect(() => {
        ws.current = new WebSocket(`ws://localhost:8080/chat/${room}/${username}`);

        ws.current.onopen = () => setConnected(true);
        ws.current.onclose = () => setConnected(false);

        ws.current.onmessage = (event) => {
            const message = JSON.parse(event.data);
            setMessages(prev => [...prev, message]);
        };

        return () => ws.current.close();
    }, [room, username]);

    const sendMessage = (content) => {
        if (ws.current && connected) {
            ws.current.send(JSON.stringify({
                username,
                content,
                room,
                type: 'CHAT'
            }));
        }
    };

    return { messages, connected, sendMessage };
};
```

---

## 🚀 Part 7: Production Considerations

### 1. Scaling WebSockets

**Challenges:**
- WebSocket connections are stateful
- Sticky sessions required for load balancing
- Horizontal scaling needs shared state

**Solutions:**

**Option A: Redis for Shared State**
```java
@ApplicationScoped
public class RedisConnectionService {
    @Inject
    RedisClient redis;

    public void broadcastToRoom(String room, ChatMessage message) {
        // Publish to Redis channel
        redis.publish(room, Json.encode(message));
    }
}
```

**Option B: Message Broker (Kafka, RabbitMQ)**
```properties
# Add reactive messaging
quarkus.reactive-messaging.enabled=true
```

### 2. Security Best Practices

**Authentication:**
```java
@OnOpen
public void onOpen(Session session, @PathParam("token") String token) {
    // Validate JWT token
    if (!jwtValidator.isValid(token)) {
        session.close(new CloseReason(CloseCodes.VIOLATED_POLICY, "Unauthorized"));
        return;
    }
    // Continue...
}
```

**Rate Limiting:**
```java
private final Map<String, RateLimiter> rateLimiters = new ConcurrentHashMap<>();

@OnMessage
public void onMessage(Session session, String message) {
    RateLimiter limiter = rateLimiters.computeIfAbsent(
        session.getId(),
        k -> RateLimiter.create(10.0) // 10 messages per second
    );

    if (!limiter.tryAcquire()) {
        sendError(session, "Rate limit exceeded");
        return;
    }
    // Process message...
}
```

### 3. Monitoring

**Custom Metrics:**
```java
@Inject
MeterRegistry registry;

private Counter messagesCounter = Counter.builder("websocket.messages.total")
    .description("Total WebSocket messages")
    .register(registry);

private Gauge activeConnections = Gauge.builder("websocket.connections.active",
    connectionService::getTotalConnections)
    .register(registry);
```

### 4. Error Handling

**Graceful Degradation:**
```java
@OnError
public void onError(Session session, Throwable error) {
    if (error instanceof IOException) {
        // Network issue - clean disconnect
        LOGGER.warn("Network error: {}", error.getMessage());
    } else {
        // Unexpected error
        LOGGER.error("WebSocket error", error);
    }
    closeConnection(session);
}
```

---

## 🐛 Troubleshooting

### Issue 1: WebSocket Connection Failed

**Symptoms:** Unable to establish WebSocket connection

**Solutions:**
```bash
# Check if port is available
netstat -ano | findstr :8080

# Verify WebSocket is enabled
curl http://localhost:8080/q/health

# Check CORS settings
# Add your domain to application.properties
quarkus.http.cors.origins=http://localhost:3000
```

### Issue 2: Messages Not Broadcasting

**Symptoms:** Messages sent but not received by other clients

**Debug:**
```bash
# Check connection registration
curl http://localhost:8080/api/chat/stats

# Enable debug logging
quarkus.log.category."com.learning.websocket".level=DEBUG
```

### Issue 3: SSE Connection Timeout

**Symptoms:** SSE stream closes after period of inactivity

**Solution:** Use heartbeat endpoint
```javascript
const eventSource = new EventSource(
    'http://localhost:8080/api/notifications/stream/user/user123/keepalive'
);
```

---

## 📚 Additional Resources

- [Quarkus WebSocket Guide](https://quarkus.io/guides/websockets)
- [WebSocket API Specification](https://www.rfc-editor.org/rfc/rfc6455)
- [Server-Sent Events Guide](https://developer.mozilla.org/en-US/docs/Web/API/Server-sent_events)
- [Mutiny Reactive Programming](https://smallrye.io/smallrye-mutiny/)

---

## 🎉 Conclusion

You've successfully implemented:
- ✅ Real-time WebSocket chat with rooms
- ✅ Server-Sent Events for notifications
- ✅ Connection and user management
- ✅ Broadcasting and targeted messaging
- ✅ REST API for monitoring
- ✅ Comprehensive tests

**Next Steps:**
1. Add persistent message history (database)
2. Implement private messaging
3. Add file sharing capability
4. Integrate with authentication
5. Deploy with load balancing

---

**Last Updated:** 2025-01-13
**Module:** 13 - WebSockets & Real-Time Communication
**Status:** Complete ✅
