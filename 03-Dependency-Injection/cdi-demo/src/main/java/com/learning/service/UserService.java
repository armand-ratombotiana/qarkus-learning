package com.learning.service;

import com.learning.User;
import com.learning.event.UserCreatedEvent;
import com.learning.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.Optional;

/**
 * User service - demonstrates constructor injection
 */
@ApplicationScoped
public class UserService {

    private static final Logger LOG = Logger.getLogger(UserService.class);

    private final UserRepository repository;
    private final Event<UserCreatedEvent> userCreatedEvent;

    /**
     * Constructor injection (recommended approach)
     */
    @Inject
    public UserService(UserRepository repository, Event<UserCreatedEvent> userCreatedEvent) {
        this.repository = repository;
        this.userCreatedEvent = userCreatedEvent;
        LOG.info("UserService created with constructor injection");
    }

    public List<User> getAllUsers() {
        LOG.info("Getting all users");
        return repository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        LOG.infof("Getting user by id: %d", id);
        return repository.findById(id);
    }

    public Optional<User> getUserByUsername(String username) {
        LOG.infof("Getting user by username: %s", username);
        return repository.findByUsername(username);
    }

    public User createUser(User user) {
        LOG.infof("Creating user: %s", user.getUsername());

        // Save user
        User savedUser = repository.save(user);

        // Fire CDI event
        userCreatedEvent.fire(new UserCreatedEvent(savedUser));

        return savedUser;
    }

    public void deleteUser(Long id) {
        LOG.infof("Deleting user: %d", id);
        repository.delete(id);
    }

    public long countUsers() {
        return repository.count();
    }
}
