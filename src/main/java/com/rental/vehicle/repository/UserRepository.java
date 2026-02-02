package com.rental.vehicle.repository;

import com.rental.vehicle.model.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    
    // Create a new user
    int save(User user);
    
    // Update an existing user
    boolean update(User user);
    
    // Find a user by ID
    Optional<User> findById(int userId);
    
    // Find a user by username
    Optional<User> findByUsername(String username);
    
    // Find a user by email
    Optional<User> findByEmail(String email);
    
    // Get all users
    List<User> findAll();
    
    // Get all users by role
    List<User> findByRole(String role);
    
    // Delete a user
    boolean delete(int userId);
    
    // Activate or deactivate a user
    boolean updateStatus(int userId, boolean active);
    
    // Change user password
    boolean updatePassword(int userId, String newPassword);
    
    // Count total users
    int countUsers();
    
    // Count users by role
    int countUsersByRole(String role);
}