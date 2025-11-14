package com.learning.repository;

import com.learning.model.User;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * In-memory user repository
 */
@ApplicationScoped
public class UserRepository {

    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public UserRepository() {
        // Initialize with sample data
        createUser(new User(null, "alice", "alice@example.com", "Alice", "Smith", 28, "USER"));
        createUser(new User(null, "bob", "bob@example.com", "Bob", "Johnson", 35, "ADMIN"));
        createUser(new User(null, "charlie", "charlie@example.com", "Charlie", "Brown", 42, "MODERATOR"));
    }

    public User createUser(User user) {
        user.setId(idGenerator.incrementAndGet());
        users.put(user.getId(), user);
        return user;
    }

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    public Optional<User> findByUsername(String username) {
        return users.values().stream()
            .filter(u -> u.getUsername().equals(username))
            .findFirst();
    }

    public Optional<User> findByEmail(String email) {
        return users.values().stream()
            .filter(u -> u.getEmail().equals(email))
            .findFirst();
    }

    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    public List<User> findAll(int page, int size) {
        return users.values().stream()
            .skip((long) page * size)
            .limit(size)
            .collect(Collectors.toList());
    }

    public List<User> findByRole(String role) {
        return users.values().stream()
            .filter(u -> u.getRole().equals(role))
            .collect(Collectors.toList());
    }

    public List<User> findByStatus(String status) {
        return users.values().stream()
            .filter(u -> u.getStatus().equals(status))
            .collect(Collectors.toList());
    }

    public List<User> searchByName(String name) {
        String lowerName = name.toLowerCase();
        return users.values().stream()
            .filter(u -> u.getFirstName().toLowerCase().contains(lowerName) ||
                        u.getLastName().toLowerCase().contains(lowerName))
            .collect(Collectors.toList());
    }

    public User updateUser(User user) {
        users.put(user.getId(), user);
        return user;
    }

    public boolean deleteUser(Long id) {
        return users.remove(id) != null;
    }

    public long count() {
        return users.size();
    }

    public boolean existsByUsername(String username) {
        return users.values().stream()
            .anyMatch(u -> u.getUsername().equals(username));
    }

    public boolean existsByEmail(String email) {
        return users.values().stream()
            .anyMatch(u -> u.getEmail().equals(email));
    }
}
