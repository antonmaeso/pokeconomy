package com.anton.service;

import com.anton.core.model.User;

/**
 * Interface for user management operations
 */
public interface UserServiceInterface {
    
    /**
     * Creates a new user with the given username
     * 
     * @param username the username for the new user
     * @return the created User object
     * @throws com.anton.exception.UserLoginException if a user with the given username already exists
     */
    User createUser(String username);
    
    /**
     * Retrieves a user by username
     * 
     * @param username the username to look up
     * @return the User object
     * @throws com.anton.exception.UserLoginException if no user with the given username exists
     */
    User get(String username);
}