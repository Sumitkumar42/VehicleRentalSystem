package com.rental.vehicle.service;

import com.rental.vehicle.model.User;
import java.util.List;
import java.util.Optional;

public interface UserService {
    
    // Register a new user
    int registerUser(User user);
    
    // Update user profile
    boolean updateUser(User user);
    
    // Get user by ID
    Optional<User> getUserById(int userId);
    
    // Get user by username
    Optional<User> getUserByUsername(String username);
    
    // Get user by email
    Optional<User> getUserByEmail(String email);
    
    // Get all users
    List<User> getAllUsers();
    
    // Get users by role
    List<User> getUsersByRole(String role);
    
    // Delete a user
    boolean deleteUser(int userId);
    
    // Activate or deactivate a user
    boolean updateUserStatus(int userId, boolean active);
    
    // Change user password
    boolean changePassword(int userId, String currentPassword, String newPassword);
    
    // Reset user password (admin function)
    boolean resetPassword(int userId, String newPassword);
    
    // Authenticate user
    boolean authenticateUser(String username, String password);
    
    // Check if username exists
    boolean isUsernameExists(String username);
    
    // Check if email exists
    boolean isEmailExists(String email);
    
    // Get dashboard statistics
    int countTotalUsers();
    int countUsersByRole(String role);
}