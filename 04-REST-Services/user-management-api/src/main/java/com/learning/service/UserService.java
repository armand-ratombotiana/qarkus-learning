package com.learning.service;

import com.learning.dto.PagedResponse;
import com.learning.dto.UserCreateRequest;
import com.learning.dto.UserUpdateRequest;
import com.learning.exception.DuplicateUserException;
import com.learning.exception.UserNotFoundException;
import com.learning.model.User;
import com.learning.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic for user management
 */
@ApplicationScoped
public class UserService {

    private static final Logger LOG = Logger.getLogger(UserService.class);

    private final UserRepository repository;

    @Inject
    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User createUser(UserCreateRequest request) {
        LOG.infof("Creating user: %s", request.getUsername());

        // Check for duplicates
        if (repository.existsByUsername(request.getUsername())) {
            throw new DuplicateUserException("username", request.getUsername());
        }
        if (repository.existsByEmail(request.getEmail())) {
            throw new DuplicateUserException("email", request.getEmail());
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setAge(request.getAge());
        user.setRole(request.getRole());
        user.setStatus("ACTIVE");

        User created = repository.createUser(user);
        LOG.infof("User created with id: %d", created.getId());
        return created;
    }

    public User getUserById(Long id) {
        LOG.debugf("Fetching user by id: %d", id);
        return repository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
    }

    public User getUserByUsername(String username) {
        LOG.debugf("Fetching user by username: %s", username);
        return repository.findByUsername(username)
            .orElseThrow(() -> new UserNotFoundException(username));
    }

    public List<User> getAllUsers() {
        LOG.debug("Fetching all users");
        return repository.findAll();
    }

    public PagedResponse<User> getAllUsers(int page, int size) {
        LOG.debugf("Fetching users - page: %d, size: %d", page, size);
        List<User> users = repository.findAll(page, size);
        long total = repository.count();
        return new PagedResponse<>(users, page, size, total);
    }

    public List<User> getUsersByRole(String role) {
        LOG.debugf("Fetching users by role: %s", role);
        return repository.findByRole(role);
    }

    public List<User> getUsersByStatus(String status) {
        LOG.debugf("Fetching users by status: %s", status);
        return repository.findByStatus(status);
    }

    public List<User> searchUsersByName(String name) {
        LOG.debugf("Searching users by name: %s", name);
        return repository.searchByName(name);
    }

    public User updateUser(Long id, UserUpdateRequest request) {
        LOG.infof("Updating user: %d", id);

        User user = repository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));

        // Check for duplicate email if changed
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (repository.existsByEmail(request.getEmail())) {
                throw new DuplicateUserException("email", request.getEmail());
            }
            user.setEmail(request.getEmail());
        }

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getAge() != null) {
            user.setAge(request.getAge());
        }
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }

        user.setUpdatedAt(LocalDateTime.now());

        User updated = repository.updateUser(user);
        LOG.infof("User updated: %d", id);
        return updated;
    }

    public void deleteUser(Long id) {
        LOG.infof("Deleting user: %d", id);

        if (!repository.findById(id).isPresent()) {
            throw new UserNotFoundException(id);
        }

        repository.deleteUser(id);
        LOG.infof("User deleted: %d", id);
    }

    public long countUsers() {
        return repository.count();
    }
}
