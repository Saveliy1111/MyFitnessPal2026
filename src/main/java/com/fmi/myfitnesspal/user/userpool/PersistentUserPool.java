package com.fmi.myfitnesspal.user.userpool;

import com.fmi.myfitnesspal.storage.DataStorage;
import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;

public final class PersistentUserPool implements UserPool {
    private final UserPool memoryUserPool;
    private final DataStorage<UserPool> createdUsersStorage;
    private final Path filePath;

    public PersistentUserPool(UserPool memoryUserPool, DataStorage<UserPool> createdUsersStorage, Path filePath) {
        this.memoryUserPool = memoryUserPool;
        this.createdUsersStorage = createdUsersStorage;
        this.filePath = filePath;

        loadFromFile();
    }
    @Override
    public void addUser(User userToAdd) {
        memoryUserPool.addUser(userToAdd);

        saveToFile();
    }

    @Override
    public void removeUser(UserName targetUserName) {
        memoryUserPool.removeUser(targetUserName);

        saveToFile();
    }

    @Override
    public boolean contains(UserName targetUserName) {
        return memoryUserPool.contains(targetUserName);
    }

    @Override
    public User getUser(UserName targetUserName) {
        return memoryUserPool.getUser(targetUserName);
    }

    @Override
    public Collection<User> getAllUsers() {
        return memoryUserPool.getAllUsers();
    }

    @Override
    public void updateUser(User updatedUser) {
        memoryUserPool.updateUser(updatedUser);

        saveToFile();
    }

    @Override
    public void clear() {
        this.memoryUserPool.clear();

        saveToFile();
    }

    private void saveToFile() {
        try {
            createdUsersStorage.save(memoryUserPool, filePath);
        } catch (IOException exception) {
            System.err.println("Error during automatic save of users: " + exception.getMessage());
        }
    }

    private void loadFromFile() {
        try {
            this.createdUsersStorage.load(this.memoryUserPool, this.filePath);
        } catch (IOException exception) {
            System.err.println("Note: Could not load initial user pool. Reason: " + exception.getMessage());
        }
    }
}
