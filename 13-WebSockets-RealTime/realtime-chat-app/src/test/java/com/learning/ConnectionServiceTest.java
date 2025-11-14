package com.learning;

import com.learning.service.ConnectionService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.websocket.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Tests for ConnectionService.
 */
@QuarkusTest
class ConnectionServiceTest {

    @Inject
    ConnectionService connectionService;

    private Session mockSession1;
    private Session mockSession2;

    @BeforeEach
    void setup() {
        mockSession1 = Mockito.mock(Session.class);
        mockSession2 = Mockito.mock(Session.class);

        when(mockSession1.getId()).thenReturn("session1");
        when(mockSession1.isOpen()).thenReturn(true);

        when(mockSession2.getId()).thenReturn("session2");
        when(mockSession2.isOpen()).thenReturn(true);
    }

    @Test
    void testRegisterAndUnregisterConnection() {
        // Register connection
        connectionService.registerConnection(mockSession1, "user1", "room1");

        assertThat(connectionService.getUsername("session1")).isEqualTo("user1");
        assertThat(connectionService.getRoom("session1")).isEqualTo("room1");
        assertThat(connectionService.isSessionActive("session1")).isTrue();

        // Unregister connection
        connectionService.unregisterConnection("session1");

        assertThat(connectionService.getUsername("session1")).isNull();
        assertThat(connectionService.isSessionActive("session1")).isFalse();
    }

    @Test
    void testMultipleConnectionsInRoom() {
        connectionService.registerConnection(mockSession1, "user1", "room1");
        connectionService.registerConnection(mockSession2, "user2", "room1");

        List<String> users = connectionService.getUsersInRoom("room1");
        assertThat(users).hasSize(2).contains("user1", "user2");

        int count = connectionService.getRoomConnectionCount("room1");
        assertThat(count).isEqualTo(2);
    }

    @Test
    void testRoomExists() {
        assertThat(connectionService.roomExists("room1")).isFalse();

        connectionService.registerConnection(mockSession1, "user1", "room1");

        assertThat(connectionService.roomExists("room1")).isTrue();
    }

    @Test
    void testGetActiveRooms() {
        connectionService.registerConnection(mockSession1, "user1", "room1");
        connectionService.registerConnection(mockSession2, "user2", "room2");

        List<String> rooms = connectionService.getActiveRooms();
        assertThat(rooms).hasSize(2).contains("room1", "room2");
    }

    @Test
    void testGetStatistics() {
        connectionService.registerConnection(mockSession1, "user1", "room1");
        connectionService.registerConnection(mockSession2, "user2", "room2");

        Map<String, Object> stats = connectionService.getStatistics();

        assertThat(stats).containsKeys("totalConnections", "totalRooms", "roomConnections");
        assertThat(stats.get("totalConnections")).isEqualTo(2);
        assertThat(stats.get("totalRooms")).isEqualTo(2);
    }

    @Test
    void testGetSessionsInRoom() {
        connectionService.registerConnection(mockSession1, "user1", "room1");
        connectionService.registerConnection(mockSession2, "user2", "room1");

        List<Session> sessions = connectionService.getSessionsInRoom("room1");
        assertThat(sessions).hasSize(2).contains(mockSession1, mockSession2);
    }

    @Test
    void testEmptyRoom() {
        List<String> users = connectionService.getUsersInRoom("nonexistent");
        assertThat(users).isEmpty();

        List<Session> sessions = connectionService.getSessionsInRoom("nonexistent");
        assertThat(sessions).isEmpty();

        int count = connectionService.getRoomConnectionCount("nonexistent");
        assertThat(count).isZero();
    }
}
