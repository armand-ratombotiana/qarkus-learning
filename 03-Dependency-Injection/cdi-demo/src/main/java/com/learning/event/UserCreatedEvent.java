package com.learning.event;

import com.learning.User;

/**
 * CDI event fired when a user is created
 */
public class UserCreatedEvent {

    private final User user;

    public UserCreatedEvent(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    @Override
    public String toString() {
        return "UserCreatedEvent{user=" + user.getUsername() + "}";
    }
}
