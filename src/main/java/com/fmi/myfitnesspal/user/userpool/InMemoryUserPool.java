package com.fmi.myfitnesspal.user.userpool;

import com.fmi.myfitnesspal.constants.GlobalConstants;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class InMemoryUserPool implements UserPool {
    private Map<UserName, User> users;

    public InMemoryUserPool() {
        this.users = new HashMap<>();
    }

    @Override
    public void addUser(User userToAdd) {
        if (contains(userToAdd.getUserName())) {
            throw new IllegalArgumentException(GlobalConstants.ALREADY_ADDED_USER_MESSAGE);
        }

        this.users.put(userToAdd.getUserName(), userToAdd);
    }

    @Override
    public void removeUser(UserName targetUserName) {
        if (!contains(targetUserName)) {
            throw new IllegalArgumentException(GlobalConstants.NOT_EXISTING_USER_MESSAGE);
        }

        this.users.remove(targetUserName);
    }

    @Override
    public boolean contains(UserName targetUserName) {
        if (targetUserName == null) {
            return false;
        }

        return this.users.containsKey(targetUserName);
    }

    @Override
    public User getUser(UserName targetUserName) {
        if (!contains(targetUserName)) {
            throw new IllegalArgumentException(GlobalConstants.NOT_EXISTING_USER_MESSAGE);
        }

        return this.users.get(targetUserName);
    }

    @Override
    public Collection<User> getAllUsers() {
        return Collections.unmodifiableCollection(this.users.values());
    }

    @Override
    public void updateUser(User updatedUser) {
        if (!contains(updatedUser.getUserName())) {
            throw new IllegalArgumentException(GlobalConstants.NOT_EXISTING_USER_MESSAGE);
        }

        this.users.put(updatedUser.getUserName(), updatedUser);
    }

    @Override
    public void clear() {
        this.users.clear();
    }
}
