package com.fmi.myfitnesspal.user.userpool;

import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;

import java.util.Collection;

/**
 * Interface representing a pool of users in the system.
 * Provides functionality to manage and query user data.
 */
public interface UserPool {
    /**
     * Adds a new user to the pool.
     *
     * @param userToAdd The User object containing biometric and identity data.
     * @throws IllegalArgumentException if userToAdd or their username is null.
     */
    void addUser(User userToAdd);

    /**
     * Removes an existing user from the pool.
     *
     * @param targetUserName The UserName object to be removed.
     */
    void removeUser(UserName targetUserName);

    /**
     * Checks if a user with the specified username exists in the pool.
     *
     * @param targetUserName The unique identifier {@link UserName} to check for.
     * @return true if the user exists, false otherwise.
     */
    boolean contains(UserName targetUserName);

    /**
     * Retrieves a User object based on their unique identifier.
     *
     * @param targetUserName The unique identifier {@link UserName} of the user.
     * @return The User object associated with the username, or null if not found.
     */
    User getUser(UserName targetUserName);

    /**
     * Retrieves all users currently stored in the pool.
     *
     * @return a collection of all User objects
     */
    Collection<User> getAllUsers();

    /**
     * Updates an existing user in the pool.
     *
     * @param updatedUser The User object that is going to be updated.
     */
    void updateUser(User updatedUser);

    /**
     * Clears all users saved in the pool
     */
    void clear();
}
