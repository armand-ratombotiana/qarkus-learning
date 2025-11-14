package com.learning.repository;

import com.learning.User;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * User repository - demonstrates @ApplicationScoped bean
 */
@ApplicationScoped
public class UserRepository {

    private static final Logger LOG = Logger.getLogger(UserRepository.class);

    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public UserRepository() {
        LOG.info("UserRepository created - @ApplicationScoped");
        // Initialize with sample data
        save(new User(null, "alice", "alice@example.com", "USER"));
        save(new User(null, "bob", "bob@example.com", "USER"));
        save(new User(null, "admin", "admin@example.com", "ADMIN"));
    }

    public List<User> findAll() {
        LOG.debug("Finding all users");
        return new ArrayList<>(users.values());
    }

    public Optional<User> findById(Long id) {
        LOG.debugf("Finding user by id: %d", id);
        return Optional.ofNullable(users.get(id));
    }

    public Optional<User> findByUsername(String username) {
        LOG.debugf("Finding user by username: %s", username);
        return users.values().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst();
    }

    public User save(User user) {
        if (user.getId() == null) {
            user.setId(idGenerator.getAndIncrement());
        }
        users.put(user.getId(), user);
        LOG.infof("User saved: %s", user);
        return user;
    }

    public void delete(Long id) {
        users.remove(id);
        LOG.infof("User deleted: %d", id);
    }

    public long count() {
        return users.size();
    }
}
